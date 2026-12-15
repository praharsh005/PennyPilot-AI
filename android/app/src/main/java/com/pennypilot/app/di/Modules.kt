package com.pennypilot.app.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.pennypilot.app.BuildConfig
import com.pennypilot.app.data.local.PennyPilotDatabase
import com.pennypilot.app.data.local.MIGRATION_1_2
import com.pennypilot.app.data.local.PassphraseProvider
import com.pennypilot.app.data.local.PendingChangeDao
import com.pennypilot.app.data.local.StatementDao
import com.pennypilot.app.data.local.TokenStore
import com.pennypilot.app.data.local.TransactionDao
import com.pennypilot.app.data.remote.PennyPilotApi
import com.pennypilot.app.data.remote.AuthInterceptor
import com.pennypilot.app.data.remote.TokenAuthenticator
import com.pennypilot.app.data.repository.AuthRepository
import com.pennypilot.app.data.repository.AuthRepositoryImpl
import com.pennypilot.app.data.repository.AssistantRepository
import com.pennypilot.app.data.repository.AssistantRepositoryImpl
import com.pennypilot.app.data.repository.BudgetRepository
import com.pennypilot.app.data.repository.BudgetRepositoryImpl
import com.pennypilot.app.data.repository.InsightsRepository
import com.pennypilot.app.data.repository.InsightsRepositoryImpl
import com.pennypilot.app.data.repository.RecommendationRepository
import com.pennypilot.app.data.repository.RecommendationRepositoryImpl
import com.pennypilot.app.data.repository.StatementRepository
import com.pennypilot.app.data.repository.StatementRepositoryImpl
import com.pennypilot.app.data.repository.TransactionRepository
import com.pennypilot.app.data.repository.TransactionRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(tokenStore: TokenStore): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        return OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenStore))
            .authenticator(TokenAuthenticator(tokenStore, BuildConfig.API_BASE_URL))
            .addInterceptor(logging)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun providePennyPilotApi(client: OkHttpClient): PennyPilotApi =
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PennyPilotApi::class.java)
}

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {

    @Provides
    @Singleton
    fun providePreferencesDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> =
        androidx.datastore.preferences.core.PreferenceDataStoreFactory.create(
            produceFile = { context.preferencesDataStoreFile("pennypilot_prefs") },
        )

    @Provides
    @Singleton
    fun provideTokenStore(dataStore: DataStore<Preferences>): TokenStore = TokenStore(dataStore)
}

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun providePassphrase(passphraseProvider: PassphraseProvider): ByteArray =
        passphraseProvider.blockingGetOrCreate()

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        passphrase: ByteArray,
    ): PennyPilotDatabase {
        // Load the bundled SQLCipher native library before any connection opens.
        // sqlcipher-android 4.17 has no loadLibs API; JNI_OnLoad registers all
        // natives (incl. SQLiteConnection.nativeOpen) at dlopen time.
        System.loadLibrary("sqlcipher")
        return Room.databaseBuilder(context, PennyPilotDatabase::class.java, "pennypilot.db")
            .openHelperFactory(SupportOpenHelperFactory(passphrase))
            .addMigrations(MIGRATION_1_2)
            .build()
    }

    @Provides
    fun provideTransactionDao(db: PennyPilotDatabase): TransactionDao = db.transactionDao()

    @Provides
    fun provideStatementDao(db: PennyPilotDatabase): StatementDao = db.statementDao()

    @Provides
    fun providePendingChangeDao(db: PennyPilotDatabase): PendingChangeDao = db.pendingChangeDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    abstract fun bindAssistantRepository(impl: AssistantRepositoryImpl): AssistantRepository

    @Binds
    abstract fun bindTransactionRepository(impl: TransactionRepositoryImpl): TransactionRepository

    @Binds
    abstract fun bindStatementRepository(impl: StatementRepositoryImpl): StatementRepository

    @Binds
    abstract fun bindInsightsRepository(impl: InsightsRepositoryImpl): InsightsRepository

    @Binds
    abstract fun bindBudgetRepository(impl: BudgetRepositoryImpl): BudgetRepository

    @Binds
    abstract fun bindRecommendationRepository(impl: RecommendationRepositoryImpl): RecommendationRepository
}
