package top.mizhoubaobei.womenhealth.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import top.mizhoubaobei.womenhealth.data.database.AppDatabase
import top.mizhoubaobei.womenhealth.data.database.PeriodDao
import top.mizhoubaobei.womenhealth.data.database.HealthRecordDao
import top.mizhoubaobei.womenhealth.domain.repository.PeriodRepository
import top.mizhoubaobei.womenhealth.data.repository.PeriodRepositoryImpl
import top.mizhoubaobei.womenhealth.domain.repository.HealthRecordRepository
import top.mizhoubaobei.womenhealth.data.repository.HealthRecordRepositoryImpl
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getDatabase(context)
    }

    @Provides
    @Singleton
    fun providePeriodDao(database: AppDatabase): PeriodDao {
        return database.periodDao()
    }

    @Provides
    @Singleton
    fun provideHealthRecordDao(database: AppDatabase): HealthRecordDao {
        return database.healthRecordDao()
    }

    @Provides
    @Singleton
    fun providePeriodRepository(
        periodDao: PeriodDao
    ): PeriodRepository {
        return PeriodRepositoryImpl(periodDao)
    }

    @Provides
    @Singleton
    fun provideHealthRecordRepository(
        healthRecordDao: HealthRecordDao
    ): HealthRecordRepository {
        return HealthRecordRepositoryImpl(healthRecordDao)
    }
}
