package com.example.repository

import com.example.entity.User
import com.example.querydsl.DslQuery
import com.example.querydsl.DslQueryExecutor
import com.example.querydsl.PageResult
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional

/**
 * 用户仓库 - 演示如何使用 DSL 查询执行器
 */
@Repository
class UserRepository(
    private val dslQueryExecutor: DslQueryExecutor
) {
    
    /**
     * 根据 ID 查询用户
     */
    fun findById(id: Long): User? {
        return dslQueryExecutor.queryOne(User::class.java) {
            where {
                "id" eq id
            }
        }
    }
    
    /**
     * 根据用户名查询用户
     */
    fun findByUsername(username: String): User? {
        return dslQueryExecutor.queryOne(User::class.java) {
            where {
                "username" eq username
            }
        }
    }
    
    /**
     * 根据邮箱查询用户
     */
    fun findByEmail(email: String): User? {
        return dslQueryExecutor.queryOne(User::class.java) {
            where {
                "email" eq email
            }
        }
    }
    
    /**
     * 查询所有用户
     */
    fun findAll(): List<User> {
        return dslQueryExecutor.queryList(User::class.java) {
            orderBy {
                "id".desc()
            }
        }
    }
    
    /**
     * 根据年龄范围查询用户
     */
    fun findByAgeRange(minAge: Int, maxAge: Int): List<User> {
        return dslQueryExecutor.queryList(User::class.java) {
            where {
                "age" ge minAge
                "age" le maxAge
            }
            orderBy {
                "age".asc()
            }
        }
    }
    
    /**
     * 根据状态查询用户列表
     */
    fun findByStatus(status: Int): List<User> {
        return dslQueryExecutor.queryList(User::class.java) {
            where {
                "status" eq status
            }
            orderBy {
                "createdAt".desc()
            }
        }
    }
    
    /**
     * 模糊查询用户名
     */
    fun searchByUsername(keyword: String): List<User> {
        return dslQueryExecutor.queryList(User::class.java) {
            where {
                "username" like "%$keyword%"
            }
        }
    }
    
    /**
     * 查询指定 ID 集合的用户
     */
    fun findByIds(ids: Collection<Long>): List<User> {
        return dslQueryExecutor.queryList(User::class.java) {
            where {
                "id" in ids
            }
        }
    }
    
    /**
     * 分页查询用户
     */
    fun findPaged(page: Int, size: Int): PageResult<User> {
        return dslQueryExecutor.queryPage(User::class.java, page, size) {
            orderBy {
                "id".desc()
            }
        }
    }
    
    /**
     * 分页条件查询用户
     */
    fun findPagedByStatusAndAge(status: Int, minAge: Int, page: Int, size: Int): PageResult<User> {
        return dslQueryExecutor.queryPage(User::class.java, page, size) {
            where {
                "status" eq status
                "age" ge minAge
            }
            orderBy {
                "createdAt".desc()
            }
        }
    }
    
    /**
     * 统计活跃用户数
     */
    fun countActiveUsers(): Long {
        return dslQueryExecutor.count(User::class.java) {
            where {
                "status" eq 1
            }
        }
    }
    
    /**
     * 统计指定年龄范围的用户数
     */
    fun countByAgeRange(minAge: Int, maxAge: Int): Long {
        return dslQueryExecutor.count(User::class.java) {
            where {
                "age" ge minAge
                "age" le maxAge
            }
        }
    }
    
    /**
     * 更新用户状态
     */
    @Transactional
    fun updateStatus(userId: Long, newStatus: Int): Int {
        return dslQueryExecutor.update(User::class.java,
            block = {
                where {
                    "id" eq userId
                }
            },
            updateBlock = {
                "status" setTo newStatus
            }
        )
    }
    
    /**
     * 批量更新用户状态
     */
    @Transactional
    fun updateStatusByAgeRange(minAge: Int, maxAge: Int, newStatus: Int): Int {
        return dslQueryExecutor.update(User::class.java,
            block = {
                where {
                    "age" ge minAge
                    "age" le maxAge
                }
            },
            updateBlock = {
                "status" setTo newStatus
            }
        )
    }
    
    /**
     * 删除用户
     */
    @Transactional
    fun deleteUser(userId: Long): Int {
        return dslQueryExecutor.delete(User::class.java) {
            where {
                "id" eq userId
            }
        }
    }
    
    /**
     * 批量删除指定状态的用户
     */
    @Transactional
    fun deleteByStatus(status: Int): Int {
        return dslQueryExecutor.delete(User::class.java) {
            where {
                "status" eq status
            }
        }
    }
    
    /**
     * 查询指定字段
     */
    fun findUserNamesAndEmails(): List<UserNameEmailProjection> {
        // 注意：这里需要自定义投影接口或 DTO
        // 实际使用时可以返回 Map 或者自定义 DTO
        return emptyList()
    }
}

/**
 * 用户姓名和邮箱投影接口
 */
interface UserNameEmailProjection {
    val username: String
    val email: String
}
