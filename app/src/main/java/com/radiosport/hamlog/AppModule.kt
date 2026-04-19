package com.radiosport.hamlog

import android.content.Context
import com.radiosport.hamlog.data.db.AppDatabase
import com.radiosport.hamlog.data.db.dao.QsoDao
import com.radiosport.hamlog.data.db.dao.UserDao
import com.radiosport.hamlog.util.CallsignLookup
import com.radiosport.hamlog.util.DxClusterClient
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        AppDatabase.getInstance(context)

    @Provides @Singleton
    fun provideQsoDao(db: AppDatabase): QsoDao = db.qsoDao()

    @Provides @Singleton
    fun provideUserDao(db: AppDatabase): UserDao = db.userDao()

    @Provides @Singleton
    fun provideCallsignLookup(): CallsignLookup = CallsignLookup()

    @Provides @Singleton
    fun provideDxClusterClient(): DxClusterClient = DxClusterClient()
}
