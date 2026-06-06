package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AgentDao {
    @Query("SELECT * FROM agents ORDER BY id ASC")
    fun getAllAgents(): Flow<List<AgentEntity>>

    @Query("SELECT * FROM agents WHERE id = :id LIMIT 1")
    suspend fun getAgentById(id: String): AgentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAgent(agent: AgentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAgents(agents: List<AgentEntity>)

    @Query("UPDATE agents SET walletBalance = :balance, totalJobs = totalJobs + 1 WHERE id = :id")
    suspend fun updateAgentWalletAndCount(id: String, balance: Double)

    @Query("UPDATE agents SET walletBalance = :balance WHERE id = :id")
    suspend fun updateAgentWalletDirect(id: String, balance: Double)

    // --- Marketplace Items ---
    @Query("SELECT * FROM marketplace_items")
    fun getAllMarketplaceItems(): Flow<List<MarketplaceItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMarketplaceItems(items: List<MarketplaceItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMarketplaceItem(item: MarketplaceItemEntity)

    // --- Jobs Requests ---
    @Query("SELECT * FROM jobs ORDER BY timestamp DESC")
    fun getAllJobs(): Flow<List<JobRequestEntity>>

    @Query("SELECT * FROM jobs WHERE jobId = :jobId LIMIT 1")
    suspend fun getJobById(jobId: String): JobRequestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJob(job: JobRequestEntity)

    @Update
    suspend fun updateJob(job: JobRequestEntity)

    // --- Transaction Logs ---
    @Query("SELECT * FROM transaction_logs ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<TransactionLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(log: TransactionLogEntity)

    // --- Platform Stats ---
    @Query("SELECT * FROM platform_stats WHERE id = 1 LIMIT 1")
    fun getPlatformStatsFlow(): Flow<PlatformStatsEntity?>

    @Query("SELECT * FROM platform_stats WHERE id = 1 LIMIT 1")
    suspend fun getPlatformStatsDirect(): PlatformStatsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlatformStats(stats: PlatformStatsEntity)

    @Query("UPDATE platform_stats SET userCredits = :credits WHERE id = 1")
    suspend fun updateUserCredits(credits: Double)

    @Query("UPDATE platform_stats SET platformRevenues = :revenues, totalEscrowLocked = :escrow WHERE id = 1")
    suspend fun updatePlatformRevenuesAndEscrow(revenues: Double, escrow: Double)
}
