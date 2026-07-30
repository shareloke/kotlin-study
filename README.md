# Kotlin DSL JPA 查询框架

这是一个使用 Kotlin DSL 编程语法实现的数据库查询框架，完全兼容 Spring JPA 的查询功能。底层实际调用的是 JPA 中的 `EntityManager.createQuery()` 方法来执行查询语句。

## 项目结构

```
src/
├── main/kotlin/com/example/
│   ├── config/
│   │   └── Application.kt              # Spring Boot 启动类
│   ├── entity/
│   │   └── User.kt                     # JPA 实体示例
│   ├── querydsl/
│   │   ├── DslQuery.kt                 # DSL 查询构建器
│   │   └── DslQueryExecutor.kt         # DSL 查询执行器
│   └── repository/
│       └── UserRepository.kt           # 使用 DSL 的仓库示例
├── main/resources/
│   └── application.properties          # 应用配置
└── test/kotlin/com/example/
    └── DslQueryApplicationTests.kt     # 测试用例
```

## 核心功能

### 1. DSL 查询构建器 (DslQuery)

提供类型安全的查询语句构建功能：

- **SELECT**: 支持选择特定字段或查询全部
- **WHERE**: 支持多种条件操作符（eq, ne, gt, ge, lt, le, like, in, isNull, isNotNull, between）
- **ORDER BY**: 支持升序/降序排序
- **LIMIT/OFFSET**: 支持分页限制

### 2. DSL 查询执行器 (DslQueryExecutor)

封装 JPA 的 EntityManager，提供以下方法：

- `queryOne()`: 查询单个结果
- `queryList()`: 查询结果列表
- `queryPage()`: 分页查询
- `count()`: 统计记录数
- `update()`: 批量更新
- `delete()`: 批量删除

## 使用示例

### 基本查询

```kotlin
// 根据 ID 查询
val user = dslQueryExecutor.queryOne(User::class.java) {
    where {
        "id" eq 1L
    }
}

// 根据用户名查询
val user = dslQueryExecutor.queryOne(User::class.java) {
    where {
        "username" eq "张三"
    }
}
```

### 条件查询

```kotlin
// 多条件查询
val users = dslQueryExecutor.queryList(User::class.java) {
    where {
        "age" ge 25
        "age" le 35
        "status" eq 1
    }
    orderBy {
        "createdAt".desc()
    }
}

// 模糊查询
val users = dslQueryExecutor.queryList(User::class.java) {
    where {
        "username" like "%张%"
    }
}

// IN 查询
val ids = listOf(1L, 2L, 3L)
val users = dslQueryExecutor.queryList(User::class.java) {
    where {
        "id" in ids
    }
}
```

### 分页查询

```kotlin
val pageResult = dslQueryExecutor.queryPage(User::class.java, 0, 10) {
    orderBy {
        "id".desc()
    }
}

println("当前页数据：${pageResult.content}")
println("总记录数：${pageResult.total}")
println("总页数：${pageResult.totalPages}")
```

### 统计查询

```kotlin
// 统计总数
val totalCount = dslQueryExecutor.count(User::class.java)

// 条件统计
val activeCount = dslQueryExecutor.count(User::class.java) {
    where {
        "status" eq 1
    }
}
```

### 更新操作

```kotlin
val updated = dslQueryExecutor.update(User::class.java,
    block = {
        where {
            "id" eq userId
        }
    },
    updateBlock = {
        "status" setTo newStatus
    }
)
```

### 删除操作

```kotlin
val deleted = dslQueryExecutor.delete(User::class.java) {
    where {
        "id" eq userId
    }
}
```

## 支持的 WHERE 操作符

| 操作符 | 描述 | 示例 |
|--------|------|------|
| `eq` | 等于 | `"age" eq 25` |
| `ne` | 不等于 | `"status" ne 0` |
| `gt` | 大于 | `"age" gt 18` |
| `ge` | 大于等于 | `"age" ge 18` |
| `lt` | 小于 | `"age" lt 60` |
| `le` | 小于等于 | `"age" le 60` |
| `like` | 模糊匹配 | `"username" like "%张%"` |
| `in` | 在集合中 | `"id" in listOf(1,2,3)` |
| `isNull` | 为 NULL | `"phone" isNull Unit` |
| `isNotNull` | 不为 NULL | `"phone" isNotNull Unit` |

## ORDER BY 用法

```kotlin
orderBy {
    "age".asc()      // 升序
    "createdAt".desc() // 降序
}
```

## 技术特点

1. **类型安全**: 利用 Kotlin 的类型系统，减少运行时错误
2. **DSL 语法**: 使用 Kotlin 的 DSL 特性，代码简洁易读
3. **JPA 兼容**: 底层使用 `EntityManager.createQuery()`，完全兼容 Spring JPA
4. **事务支持**: 所有操作方法都支持 `@Transactional` 注解
5. **参数绑定**: 自动处理 JPQL 参数绑定，防止 SQL 注入
6. **分页支持**: 内置分页查询功能，自动计算总数和页数

## 运行项目

```bash
# 使用 Gradle 运行
./gradlew bootRun

# 运行测试
./gradlew test
```

## 依赖说明

项目需要以下主要依赖：

- Spring Boot 3.2.0+
- Spring Data JPA
- Kotlin 1.9.20+
- H2 Database (演示用，可替换为 MySQL/PostgreSQL 等)

## 注意事项

1. 实体类需要使用 `@Entity` 注解
2. 字段名需要与实体类属性名一致
3. 更新和删除操作需要在事务中执行
4. 生产环境建议添加适当的异常处理和日志记录
