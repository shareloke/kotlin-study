package com.example.entity

import jakarta.persistence.*

@Entity
@Table(name = "users")
data class User(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    
    @Column(nullable = false, length = 50)
    val username: String,
    
    @Column(nullable = false, length = 100)
    val email: String,
    
    @Column(length = 20)
    val phone: String? = null,
    
    @Column(nullable = false)
    val age: Int = 0,
    
    @Column(nullable = false)
    val status: Int = 1, // 1: 激活，0: 禁用
    
    @Column(name = "created_at")
    val createdAt: java.time.LocalDateTime = java.time.LocalDateTime.now()
)
