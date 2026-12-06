package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.entity.InvoiceEntity
import com.example.data.entity.NotificationEntity
import com.example.data.entity.OrderEntity
import com.example.data.entity.StockItemEntity
import com.example.data.entity.StockLogEntity
import com.example.data.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users ORDER BY fullName ASC")
    fun getAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users")
    suspend fun getAllUsersList(): List<UserEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun getAllOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders")
    suspend fun getAllOrdersList(): List<OrderEntity>

    @Query("SELECT * FROM orders WHERE status = :status ORDER BY createdAt DESC")
    fun getOrdersByStatus(status: String): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE id = :orderId LIMIT 1")
    suspend fun getOrderById(orderId: String): OrderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity)

    @Update
    suspend fun updateOrder(order: OrderEntity)

    @Query("UPDATE orders SET status = :status, approvedBy = :approvedBy, approvalNotes = :notes WHERE id = :orderId")
    suspend fun updateOrderStatus(orderId: String, status: String, approvedBy: String?, notes: String?)

    @Query("UPDATE orders SET status = :status, trackingLocation = :location WHERE id = :orderId")
    suspend fun updateShippingStatus(orderId: String, status: String, location: String)

    @Query("SELECT COUNT(*) FROM orders WHERE status = 'WAITING_APPROVAL'")
    fun getPendingApprovalCount(): Flow<Int>
}

@Dao
interface StockDao {
    @Query("SELECT * FROM stock_items ORDER BY name ASC")
    fun getAllStockItems(): Flow<List<StockItemEntity>>

    @Query("SELECT * FROM stock_items")
    suspend fun getAllStockItemsList(): List<StockItemEntity>

    @Query("SELECT * FROM stock_items WHERE currentStock <= minStock ORDER BY currentStock ASC")
    fun getLowStockItems(): Flow<List<StockItemEntity>>

    @Query("SELECT * FROM stock_items WHERE id = :id LIMIT 1")
    suspend fun getStockItemById(id: String): StockItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStockItem(item: StockItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllStockItems(items: List<StockItemEntity>)

    @Update
    suspend fun updateStockItem(item: StockItemEntity)

    @Query("UPDATE stock_items SET currentStock = :newStock, lastUpdated = :timestamp WHERE id = :id")
    suspend fun updateQuantity(id: String, newStock: Double, timestamp: Long)

    @Query("SELECT * FROM stock_logs ORDER BY timestamp DESC LIMIT 50")
    fun getRecentStockLogs(): Flow<List<StockLogEntity>>

    @Query("SELECT * FROM stock_logs")
    suspend fun getAllStockLogsList(): List<StockLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStockLog(log: StockLogEntity)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getAllNotifications(): Flow<List<NotificationEntity>>

    @Query("SELECT * FROM notifications")
    suspend fun getAllNotificationsList(): List<NotificationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: Long)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllAsRead()
}

@Dao
interface InvoiceDao {
    @Query("SELECT * FROM invoices ORDER BY createdAt DESC")
    fun getAllInvoices(): Flow<List<InvoiceEntity>>

    @Query("SELECT * FROM invoices")
    suspend fun getAllInvoicesList(): List<InvoiceEntity>

    @Query("SELECT * FROM invoices WHERE orderId = :orderId LIMIT 1")
    suspend fun getInvoiceByOrderId(orderId: String): InvoiceEntity?

    @Query("SELECT * FROM invoices WHERE invoiceNumber = :invoiceNo LIMIT 1")
    suspend fun getInvoiceByNumber(invoiceNo: String): InvoiceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoice(invoice: InvoiceEntity)
}

