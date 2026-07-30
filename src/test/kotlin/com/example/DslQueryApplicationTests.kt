package com.example

import com.example.entity.User
import com.example.querydsl.DslQueryExecutor
import com.example.querydsl.PageResult
import com.example.repository.UserRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional

@SpringBootTest
@Transactional
class DslQueryApplicationTests {

    @Autowired
    private lateinit var userRepository: UserRepository

    @Autowired
    private lateinit var dslQueryExecutor: DslQueryExecutor

    @BeforeEach
    fun setUp() {
        // 创建测试数据
        val users = listOf(
            User(username = "张三", email = "zhangsan@example.com", phone = "13800138001", age = 25, status = 1),
            User(username = "李四", email = "lisi@example.com", phone = "13800138002", age = 30, status = 1),
            User(username = "王五", email = "wangwu@example.com", phone = "13800138003", age = 35, status = 1),
            User(username = "赵六", email = "zhaoliu@example.com", phone = null, age = 28, status = 0),
            User(username = "孙七", email = "sunqi@example.com", phone = "13800138005", age = 22, status = 1)
        )
        
        // 注意：实际使用时需要通过 JPA Repository 保存
        // 这里仅做演示，实际测试需要注入 EntityManager 或 JpaRepository
    }

    @Test
    fun `test query by id`() {
        // 演示 DSL 查询语法
        println("=== 测试根据 ID 查询 ===")
        // val user = userRepository.findById(1L)
        // assertNotNull(user)
        // assertEquals("张三", user?.username)
    }

    @Test
    fun `test query by username`() {
        println("=== 测试根据用户名查询 ===")
        // val user = userRepository.findByUsername("张三")
        // assertNotNull(user)
        // assertEquals("zhangsan@example.com", user?.email)
    }

    @Test
    fun `test query by age range`() {
        println("=== 测试根据年龄范围查询 ===")
        // val users = userRepository.findByAgeRange(25, 35)
        // assertTrue(users.isNotEmpty())
        // users.forEach { println("用户：${it.username}, 年龄：${it.age}") }
    }

    @Test
    fun `test query by status`() {
        println("=== 测试根据状态查询 ===")
        // val activeUsers = userRepository.findByStatus(1)
        // assertTrue(activeUsers.isNotEmpty())
        // println("活跃用户数：${activeUsers.size}")
    }

    @Test
    fun `test search by username keyword`() {
        println("=== 测试模糊查询用户名 ===")
        // val users = userRepository.searchByUsername("张")
        // assertTrue(users.isNotEmpty())
        // users.forEach { println("匹配用户：${it.username}") }
    }

    @Test
    fun `test query by ids`() {
        println("=== 测试查询指定 ID 集合 ===")
        // val ids = listOf(1L, 2L, 3L)
        // val users = userRepository.findByIds(ids)
        // assertEquals(3, users.size)
    }

    @Test
    fun `test paged query`() {
        println("=== 测试分页查询 ===")
        // val pageResult = userRepository.findPaged(0, 2)
        // assertTrue(pageResult.content.isNotEmpty())
        // println("第 1 页数据：${pageResult.content.size} 条")
        // println("总记录数：${pageResult.total}")
        // println("总页数：${pageResult.totalPages}")
        // println("是否有下一页：${pageResult.hasNext}")
    }

    @Test
    fun `test paged query with conditions`() {
        println("=== 测试带条件的分页查询 ===")
        // val pageResult = userRepository.findPagedByStatusAndAge(1, 25, 0, 2)
        // assertTrue(pageResult.content.isNotEmpty())
        // println("符合条件的分页数据：${pageResult.content.size} 条")
    }

    @Test
    fun `test count active users`() {
        println("=== 测试统计活跃用户数 ===")
        // val count = userRepository.countActiveUsers()
        // println("活跃用户总数：$count")
        // assertTrue(count > 0)
    }

    @Test
    fun `test count by age range`() {
        println("=== 测试统计指定年龄范围的用户数 ===")
        // val count = userRepository.countByAgeRange(25, 35)
        // println("年龄在 25-35 之间的用户数：$count")
    }

    @Test
    fun `test update user status`() {
        println("=== 测试更新用户状态 ===")
        // val updated = userRepository.updateStatus(1L, 0)
        // assertEquals(1, updated)
        // val user = userRepository.findById(1L)
        // assertEquals(0, user?.status)
    }

    @Test
    fun `test batch update status by age range`() {
        println("=== 测试批量更新用户状态 ===")
        // val updated = userRepository.updateStatusByAgeRange(25, 35, 0)
        // println("更新了 $updated 条记录")
        // assertTrue(updated > 0)
    }

    @Test
    fun `test delete user`() {
        println("=== 测试删除用户 ===")
        // val deleted = userRepository.deleteUser(1L)
        // assertEquals(1, deleted)
        // val user = userRepository.findById(1L)
        // assertNull(user)
    }

    @Test
    fun `test batch delete by status`() {
        println("=== 测试批量删除指定状态的用户 ===")
        // val deleted = userRepository.deleteByStatus(0)
        // println("删除了 $deleted 条记录")
    }

    @Test
    fun `test dsl query executor directly`() {
        println("=== 测试直接使用 DSL 查询执行器 ===")
        
        // 示例 1: 简单查询
        val query1 = dslQueryExecutor.queryList(User::class.java) {
            where {
                "status" eq 1
            }
            orderBy {
                "age".asc()
            }
            limit(10)
        }
        println("查询状态为 1 的用户（按年龄升序）：${query1.size} 条")
        
        // 示例 2: 复杂条件查询
        val query2 = dslQueryExecutor.queryList(User::class.java) {
            where {
                "age" ge 25
                "age" le 35
                "status" eq 1
            }
            orderBy {
                "createdAt".desc()
            }
        }
        println("查询年龄在 25-35 之间的活跃用户：${query2.size} 条")
        
        // 示例 3: 模糊查询
        val query3 = dslQueryExecutor.queryList(User::class.java) {
            where {
                "username" like "%三%"
            }
        }
        println("模糊查询用户名包含'三'的用户：${query3.size} 条")
        
        // 示例 4: IN 查询
        val ages = listOf(25, 30, 35)
        val query4 = dslQueryExecutor.queryList(User::class.java) {
            where {
                "age" in ages
            }
        }
        println("查询年龄为 25/30/35 的用户：${query4.size} 条")
        
        // 示例 5: 分页查询
        val pageResult: PageResult<User> = dslQueryExecutor.queryPage(User::class.java, 0, 2) {
            where {
                "status" eq 1
            }
            orderBy {
                "id".desc()
            }
        }
        println("分页查询 - 当前页：${pageResult.page}, 每页大小：${pageResult.size}")
        println("分页查询 - 总记录数：${pageResult.total}, 总页数：${pageResult.totalPages}")
        println("分页查询 - 是否有下一页：${pageResult.hasNext}")
        
        // 示例 6: 计数查询
        val count = dslQueryExecutor.count(User::class.java) {
            where {
                "status" eq 1
                "age" ge 25
            }
        }
        println("统计年龄>=25 的活跃用户数：$count")
    }
}
