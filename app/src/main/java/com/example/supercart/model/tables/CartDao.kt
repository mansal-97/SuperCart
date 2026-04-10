package com.example.supercart.model.tables

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update

@Dao
interface CartDao {

    @Insert
    fun insertUser(user: User)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertProduct(product: Product)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertCartItem(cartItem: CartItem)

    @Query("SELECT * FROM product")
    fun getAllProducts(): List<Product>

    @Query("UPDATE user SET isLogin = :isLogin WHERE email_id = :email AND password = :password")
    fun updateUserLoginStatus(email: String, password: String, isLogin: Boolean)

    @Query("SELECT * FROM user WHERE email_id = :email AND password = :password LIMIT 1")
    fun getUserByEmailAndPassword(email: String, password: String): User?

    @Transaction
    @Query("SELECT * FROM product WHERE product_id IN (SELECT product_id FROM cart_item WHERE user_id = :userId)")
    fun getProductsInCart(userId: Long): List<Product>

    @Query("SELECT quantity FROM cart_item WHERE user_id = :userId AND product_id = :productId")
    fun getProductQuantityInCart(userId: Long, productId: Long): Int

    @Update
    fun updateCartItem(cartItem: CartItem)

    @Query("DELETE FROM cart_item WHERE user_id = :userId AND product_id = :productId")
    fun deleteCartItem(userId: Long, productId: Long)

    @Query("DELETE FROM cart_item WHERE user_id = :userId")
    fun clearCartForUser(userId: Long)


    @Query("SELECT user_id FROM user WHERE email_id = :email AND password = :password LIMIT 1")
    fun getUserIdByEmailAndPassword(email: String, password: String): Long?

    @Transaction
    @Query("""
        SELECT p.product_id, p.product_name, p.description, p.price, 
               p.average_rating, p.product_image_url, ci.quantity
        FROM cart_item ci
        JOIN product p ON ci.product_id = p.product_id
        WHERE ci.user_id = :userId
    """)
    fun getUserCartItems(userId: Long): List<UserCartItem>


}
