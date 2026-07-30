package com.example.querydsl

/**
 * DSL 查询构建器 - 用于构建类型安全的 JPA 查询语句
 * 支持 WHERE, SELECT, ORDER BY, LIMIT, OFFSET 等子句
 */
class DslQuery<T : Any> {
    
    var selectFields: List<String> = emptyList()
    var whereClauses: MutableList<WhereClause> = mutableListOf()
    var orderByClauses: MutableList<OrderByClause> = mutableListOf()
    var limitValue: Int? = null
    var offsetValue: Int? = null
    
    /**
     * 设置要查询的字段，如果不设置则查询所有字段 (*)
     */
    fun select(vararg fields: String) {
        selectFields = fields.toList()
    }
    
    /**
     * WHERE 子句 - 添加查询条件
     */
    fun where(block: WhereBuilder.() -> Unit) {
        val builder = WhereBuilder()
        builder.block()
        whereClauses.addAll(builder.clauses)
    }
    
    /**
     * ORDER BY 子句 - 添加排序条件
     */
    fun orderBy(block: OrderByBuilder.() -> Unit) {
        val builder = OrderByBuilder()
        builder.block()
        orderByClauses.addAll(builder.clauses)
    }
    
    /**
     * LIMIT 子句 - 限制返回结果数量
     */
    fun limit(limit: Int) {
        limitValue = limit
    }
    
    /**
     * OFFSET 子句 - 跳过指定数量的记录
     */
    fun offset(offset: Int) {
        offsetValue = offset
    }
    
    /**
     * 生成 JPQL 查询语句
     */
    fun toQuery(entityName: String): String {
        val sb = StringBuilder()
        
        // SELECT 子句
        if (selectFields.isEmpty()) {
            sb.append("SELECT e FROM $entityName e")
        } else {
            val fields = selectFields.joinToString(", ") { "e.$it" }
            sb.append("SELECT $fields FROM $entityName e")
        }
        
        // WHERE 子句
        if (whereClauses.isNotEmpty()) {
            sb.append(" WHERE ")
            sb.append(whereClauses.joinToString(" AND ") { it.toExpression() })
        }
        
        // ORDER BY 子句
        if (orderByClauses.isNotEmpty()) {
            sb.append(" ORDER BY ")
            sb.append(orderByClauses.joinToString(", ") { it.toExpression() })
        }
        
        return sb.toString()
    }
}

/**
 * WHERE 条件构建器
 */
class WhereBuilder {
    val clauses = mutableListOf<WhereClause>()
    
    infix fun String.eq(value: Any?) {
        clauses.add(WhereClause(this, Operator.EQ, value))
    }
    
    infix fun String.ne(value: Any?) {
        clauses.add(WhereClause(this, Operator.NE, value))
    }
    
    infix fun String.gt(value: Any?) {
        clauses.add(WhereClause(this, Operator.GT, value))
    }
    
    infix fun String.ge(value: Any?) {
        clauses.add(WhereClause(this, Operator.GE, value))
    }
    
    infix fun String.lt(value: Any?) {
        clauses.add(WhereClause(this, Operator.LT, value))
    }
    
    infix fun String.le(value: Any?) {
        clauses.add(WhereClause(this, Operator.LE, value))
    }
    
    infix fun String.like(pattern: String) {
        clauses.add(WhereClause(this, Operator.LIKE, pattern))
    }
    
    infix fun String.`in`(values: Collection<Any?>) {
        clauses.add(WhereClause(this, Operator.IN, values))
    }
    
    infix fun String.isNull(dummy: Unit?) {
        clauses.add(WhereClause(this, Operator.IS_NULL, null))
    }
    
    infix fun String.isNotNull(dummy: Unit?) {
        clauses.add(WhereClause(this, Operator.IS_NOT_NULL, null))
    }
    
    infix fun String.between(range: ClosedRange<Any?>) {
        clauses.add(WhereClause(this, Operator.BETWEEN, range))
    }
}

/**
 * WHERE 条件类
 */
data class WhereClause(
    val field: String,
    val operator: Operator,
    val value: Any?
) {
    fun toExpression(): String {
        return when (operator) {
            Operator.EQ -> "e.$field = :$field"
            Operator.NE -> "e.$field <> :$field"
            Operator.GT -> "e.$field > :$field"
            Operator.GE -> "e.$field >= :$field"
            Operator.LT -> "e.$field < :$field"
            Operator.LE -> "e.$field <= :$field"
            Operator.LIKE -> "e.$field LIKE :$field"
            Operator.IN -> "e.$field IN (:${field}List)"
            Operator.IS_NULL -> "e.$field IS NULL"
            Operator.IS_NOT_NULL -> "e.$field IS NOT NULL"
            Operator.BETWEEN -> "e.$field BETWEEN :${field}Start AND :${field}End"
        }
    }
}

/**
 * 操作符枚举
 */
enum class Operator {
    EQ, NE, GT, GE, LT, LE, LIKE, IN, IS_NULL, IS_NOT_NULL, BETWEEN
}

/**
 * ORDER BY 构建器
 */
class OrderByBuilder {
    val clauses = mutableListOf<OrderByClause>()
    
    fun String.asc() {
        clauses.add(OrderByClause(this, OrderDirection.ASC))
    }
    
    fun String.desc() {
        clauses.add(OrderByClause(this, OrderDirection.DESC))
    }
}

/**
 * ORDER BY 条件类
 */
data class OrderByClause(
    val field: String,
    val direction: OrderDirection
) {
    fun toExpression(): String {
        return "e.$field ${direction.name}"
    }
}

enum class OrderDirection {
    ASC, DESC
}
