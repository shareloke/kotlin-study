package com.example.querydsl

import jakarta.persistence.EntityManager
import jakarta.persistence.TypedQuery
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

/**
 * DSL 查询执行器 - 使用 Kotlin DSL 构建并执行 JPA 查询
 * 底层调用 EntityManager.createQuery() 方法执行查询
 */
@Component
class DslQueryExecutor(
    private val entityManager: EntityManager
) {
    
    /**
     * 执行查询并返回单个结果
     * @param entityClass 实体类
     * @param alias 实体别名（用于 JPQL）
     * @param block 查询 DSL 构建块
     * @return 查询结果或 null
     */
    @Transactional(readOnly = true)
    fun <T : Any> queryOne(
        entityClass: Class<T>,
        alias: String = "e",
        block: DslQuery<T>.() -> Unit
    ): T? {
        val dslQuery = DslQuery<T>()
        dslQuery.block()
        
        val jpql = dslQuery.toQuery(entityClass.simpleName)
        val typedQuery = createTypedQuery(entityClass, jpql, dslQuery)
        
        return try {
            typedQuery.resultStream
                .findFirst()
                .orElse(null)
        } catch (e: Exception) {
            throw QueryExecutionException("查询执行失败：${e.message}", e)
        }
    }
    
    /**
     * 执行查询并返回结果列表
     * @param entityClass 实体类
     * @param alias 实体别名（用于 JPQL）
     * @param block 查询 DSL 构建块
     * @return 查询结果列表
     */
    @Transactional(readOnly = true)
    fun <T : Any> queryList(
        entityClass: Class<T>,
        alias: String = "e",
        block: DslQuery<T>.() -> Unit
    ): List<T> {
        val dslQuery = DslQuery<T>()
        dslQuery.block()
        
        val jpql = dslQuery.toQuery(entityClass.simpleName)
        val typedQuery = createTypedQuery(entityClass, jpql, dslQuery)
        
        return try {
            typedQuery.resultList
        } catch (e: Exception) {
            throw QueryExecutionException("查询执行失败：${e.message}", e)
        }
    }
    
    /**
     * 执行分页查询
     * @param entityClass 实体类
     * @param page 页码（从 0 开始）
     * @param size 每页大小
     * @param block 查询 DSL 构建块（不需要在 block 中设置 limit 和 offset）
     * @return 分页查询结果
     */
    @Transactional(readOnly = true)
    fun <T : Any> queryPage(
        entityClass: Class<T>,
        page: Int,
        size: Int,
        block: DslQuery<T>.() -> Unit
    ): PageResult<T> {
        val dslQuery = DslQuery<T>()
        dslQuery.block()
        
        // 生成不带 LIMIT/OFFSET 的查询用于计数
        val countJpql = generateCountQuery(dslQuery, entityClass.simpleName)
        val totalCount = entityManager.createQuery(countJpql, Long::class.java)
            .setParameterValues(buildParameters(dslQuery))
            .singleResult
        
        // 设置分页参数
        dslQuery.limitValue = size
        dslQuery.offsetValue = page * size
        
        val jpql = dslQuery.toQuery(entityClass.simpleName)
        val typedQuery = createTypedQuery(entityClass, jpql, dslQuery)
        
        val content = try {
            typedQuery.resultList
        } catch (e: Exception) {
            throw QueryExecutionException("查询执行失败：${e.message}", e)
        }
        
        return PageResult(
            content = content,
            total = totalCount,
            page = page,
            size = size,
            totalPages = (totalCount + size - 1) / size
        )
    }
    
    /**
     * 执行更新操作
     * @param entityClass 实体类
     * @param block 查询 DSL 构建块
     * @param updateBlock 更新字段构建块
     * @return 更新的记录数
     */
    @Transactional
    fun <T : Any> update(
        entityClass: Class<T>,
        block: DslQuery<T>.() -> Unit,
        updateBlock: UpdateBuilder.() -> Unit
    ): Int {
        val dslQuery = DslQuery<T>()
        dslQuery.block()
        
        val updateBuilder = UpdateBuilder()
        updateBuilder.updateBlock()
        
        val entityName = entityClass.simpleName
        val jpql = buildUpdateQuery(entityName, updateBuilder.setClauses, dslQuery)
        
        val query = entityManager.createQuery(jpql)
        
        // 设置 UPDATE 参数
        updateBuilder.setClauses.forEach { (field, value) ->
            query.setParameter(field, value)
        }
        
        // 设置 WHERE 参数
        setWhereParameters(query, dslQuery)
        
        return try {
            query.executeUpdate()
        } catch (e: Exception) {
            throw QueryExecutionException("更新执行失败：${e.message}", e)
        }
    }
    
    /**
     * 执行删除操作
     * @param entityClass 实体类
     * @param block 查询 DSL 构建块
     * @return 删除的记录数
     */
    @Transactional
    fun <T : Any> delete(
        entityClass: Class<T>,
        block: DslQuery<T>.() -> Unit
    ): Int {
        val dslQuery = DslQuery<T>()
        dslQuery.block()
        
        val entityName = entityClass.simpleName
        val jpql = buildDeleteQuery(entityName, dslQuery)
        
        val query = entityManager.createQuery(jpql)
        setWhereParameters(query, dslQuery)
        
        return try {
            query.executeUpdate()
        } catch (e: Exception) {
            throw QueryExecutionException("删除执行失败：${e.message}", e)
        }
    }
    
    /**
     * 统计符合条件的记录数
     * @param entityClass 实体类
     * @param block 查询 DSL 构建块
     * @return 记录总数
     */
    @Transactional(readOnly = true)
    fun <T : Any> count(
        entityClass: Class<T>,
        block: DslQuery<T>.() -> Unit = {}
    ): Long {
        val dslQuery = DslQuery<T>()
        dslQuery.block()
        
        val countJpql = generateCountQuery(dslQuery, entityClass.simpleName)
        
        return try {
            entityManager.createQuery(countJpql, Long::class.java)
                .setParameterValues(buildParameters(dslQuery))
                .singleResult
        } catch (e: Exception) {
            throw QueryExecutionException("计数查询失败：${e.message}", e)
        }
    }
    
    // ==================== 私有辅助方法 ====================
    
    private fun <T : Any> createTypedQuery(
        entityClass: Class<T>,
        jpql: String,
        dslQuery: DslQuery<T>
    ): TypedQuery<T> {
        val query = entityManager.createQuery(jpql, entityClass)
        setWhereParameters(query, dslQuery)
        setLimitOffset(query, dslQuery)
        return query
    }
    
    private fun <T : Any> setWhereParameters(
        query: jakarta.persistence.Query,
        dslQuery: DslQuery<T>
    ) {
        val parameters = buildParameters(dslQuery)
        parameters.forEach { (key, value) ->
            query.setParameter(key, value)
        }
    }
    
    private fun <T : Any> buildParameters(dslQuery: DslQuery<T>): Map<String, Any?> {
        val params = mutableMapOf<String, Any?>()
        
        dslQuery.whereClauses.forEach { clause ->
            when (clause.operator) {
                Operator.IN -> {
                    @Suppress("UNCHECKED_CAST")
                    params["${clause.field}List"] = clause.value as Collection<Any?>
                }
                Operator.BETWEEN -> {
                    @Suppress("UNCHECKED_CAST")
                    val range = clause.value as ClosedRange<Any?>
                    params["${clause.field}Start"] = range.start
                    params["${clause.field}End"] = range.endInclusive
                }
                else -> {
                    params[clause.field] = clause.value
                }
            }
        }
        
        return params
    }
    
    private fun <T : Any> setLimitOffset(
        query: TypedQuery<T>,
        dslQuery: DslQuery<T>
    ) {
        dslQuery.limitValue?.let { query.maxResults = it }
        dslQuery.offsetValue?.let { query.firstResult = it }
    }
    
    private fun <T : Any> generateCountQuery(dslQuery: DslQuery<T>, entityName: String): String {
        val sb = StringBuilder("SELECT COUNT(e) FROM $entityName e")
        
        if (dslQuery.whereClauses.isNotEmpty()) {
            sb.append(" WHERE ")
            sb.append(dslQuery.whereClauses.joinToString(" AND ") { it.toExpression() })
        }
        
        return sb.toString()
    }
    
    private fun <T : Any> buildUpdateQuery(
        entityName: String,
        setClauses: List<Pair<String, Any?>>,
        dslQuery: DslQuery<T>
    ): String {
        val sb = StringBuilder("UPDATE $entityName e SET ")
        sb.append(setClauses.joinToString(", ") { (field, _) -> "e.$field = :$field" })
        
        if (dslQuery.whereClauses.isNotEmpty()) {
            sb.append(" WHERE ")
            sb.append(dslQuery.whereClauses.joinToString(" AND ") { it.toExpression() })
        }
        
        return sb.toString()
    }
    
    private fun <T : Any> buildDeleteQuery(
        entityName: String,
        dslQuery: DslQuery<T>
    ): String {
        val sb = StringBuilder("DELETE FROM $entityName e")
        
        if (dslQuery.whereClauses.isNotEmpty()) {
            sb.append(" WHERE ")
            sb.append(dslQuery.whereClauses.joinToString(" AND ") { it.toExpression() })
        }
        
        return sb.toString()
    }
}

/**
 * UPDATE 构建器
 */
class UpdateBuilder {
    val setClauses = mutableListOf<Pair<String, Any?>>()
    
    infix fun String.setTo(value: Any?) {
        setClauses.add(this to value)
    }
}

/**
 * 分页结果封装类
 */
data class PageResult<T>(
    val content: List<T>,
    val total: Long,
    val page: Int,
    val size: Int,
    val totalPages: Long
) {
    val hasNext: Boolean get() = page < totalPages - 1
    val hasPrevious: Boolean get() = page > 0
}

/**
 * 查询执行异常
 */
class QueryExecutionException(message: String, cause: Throwable? = null) : 
    RuntimeException(message, cause)
