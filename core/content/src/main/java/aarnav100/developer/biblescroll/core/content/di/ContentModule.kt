package aarnav100.developer.biblescroll.core.content.di

import aarnav100.developer.biblescroll.core.content.BundledDevotionals
import aarnav100.developer.biblescroll.core.content.DevotionalDownloader
import aarnav100.developer.biblescroll.core.content.DevotionalImporter
import aarnav100.developer.biblescroll.core.content.DevotionalRepository
import aarnav100.developer.biblescroll.core.content.DevotionalStore
import aarnav100.developer.biblescroll.core.content.RoomDevotionalStore
import aarnav100.developer.biblescroll.core.content.db.DevotionalDao
import aarnav100.developer.biblescroll.core.content.AndroidAssetSource
import aarnav100.developer.biblescroll.core.content.BookDownloader
import aarnav100.developer.biblescroll.core.content.BookImporter
import aarnav100.developer.biblescroll.core.content.BuildConfig
import aarnav100.developer.biblescroll.core.content.BundledContent
import aarnav100.developer.biblescroll.core.content.ContentCache
import aarnav100.developer.biblescroll.core.content.ContentStore
import aarnav100.developer.biblescroll.core.content.DiscoverRepository
import aarnav100.developer.biblescroll.core.content.StudyRepository
import aarnav100.developer.biblescroll.core.content.StudyLanguage
import aarnav100.developer.biblescroll.core.content.db.ContentDao
import aarnav100.developer.biblescroll.core.content.db.ContentDatabase
import aarnav100.developer.biblescroll.core.content.db.RoomContentStore
import aarnav100.developer.biblescroll.core.content.net.AndroidNetworkMonitor
import aarnav100.developer.biblescroll.core.content.net.ContentApi
import aarnav100.developer.biblescroll.core.content.net.FirestoreApi
import aarnav100.developer.biblescroll.core.content.CommunityContentRepository
import aarnav100.developer.biblescroll.core.content.CommunityHistoryRepository
import aarnav100.developer.biblescroll.core.content.MinistryImages
import aarnav100.developer.biblescroll.core.content.CommunityCounter
import aarnav100.developer.biblescroll.core.content.ContentInfo
import aarnav100.developer.biblescroll.core.content.net.NetworkMonitor
import android.content.Context
import androidx.room.Room
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.File
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ContentModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json { ignoreUnknownKeys = true }

    @Provides
    @Singleton
    fun provideContentDatabase(@ApplicationContext context: Context): ContentDatabase =
        // A cache of re-downloadable content: rebuilding it on a schema change is fine (bundled books re-import).
        Room.databaseBuilder(context, ContentDatabase::class.java, ContentDatabase.FILE_NAME)
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides
    fun provideContentDao(db: ContentDatabase): ContentDao = db.contentDao()

    @Provides
    fun provideDevotionalDao(db: ContentDatabase): DevotionalDao = db.devotionalDao()

    @Provides
    @Singleton
    fun provideDevotionalImporter(store: DevotionalStore, json: Json): DevotionalImporter = DevotionalImporter(store, json)

    @Provides
    @Singleton
    fun provideDevotionalDownloader(
        api: ContentApi,
        store: DevotionalStore,
        importer: DevotionalImporter,
        @ApplicationContext context: Context,
    ): DevotionalDownloader = DevotionalDownloader(
        api, store, importer, File(context.cacheDir, "devotional-downloads"),
        CoroutineScope(SupervisorJob() + Dispatchers.IO), Dispatchers.IO, BuildConfig.CONTENT_BASE_URL,
    )

    @Provides
    @Singleton
    fun provideDevotionalRepository(
        store: DevotionalStore,
        downloader: DevotionalDownloader,
        network: NetworkMonitor,
        json: Json,
    ): DevotionalRepository = DevotionalRepository(store, downloader, network, json, Dispatchers.Default)

    @Provides
    @Singleton
    fun provideBundledDevotionals(
        @ApplicationContext context: Context,
        store: DevotionalStore,
        importer: DevotionalImporter,
        json: Json,
    ): BundledDevotionals = BundledDevotionals(AndroidAssetSource(context.assets), store, importer, json, Dispatchers.IO)

    @Provides
    @Singleton
    fun provideOkHttp(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build() // no cookie jar, no interceptors that add identifiers

    @Provides
    @Singleton
    fun provideContentApi(client: OkHttpClient, json: Json): ContentApi = Retrofit.Builder()
        .baseUrl(BuildConfig.CONTENT_BASE_URL)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(ContentApi::class.java)

    /** Downloads outlive the screen that started them, so a half-read book isn't thrown away. */
    @Provides
    @Singleton
    fun provideDownloader(
        api: ContentApi,
        store: ContentStore,
        importer: BookImporter,
        @ApplicationContext context: Context,
    ): BookDownloader = BookDownloader(
        api, store, importer, File(context.cacheDir, "study-downloads"),
        CoroutineScope(SupervisorJob() + Dispatchers.IO), Dispatchers.IO, BuildConfig.CONTENT_BASE_URL,
    )

    @Provides
    @Singleton
    fun provideStudyRepository(
        store: ContentStore,
        downloader: BookDownloader,
        network: NetworkMonitor,
        json: Json,
        language: StudyLanguage,
    ): StudyRepository = StudyRepository(store, downloader, network, json, Dispatchers.Default, language)

    @Provides
    @Singleton
    fun provideDiscoverRepository(
        api: ContentApi,
        store: ContentStore,
        json: Json,
        @ApplicationContext context: Context,
    ): DiscoverRepository = DiscoverRepository(
        api, ContentCache(File(context.filesDir, "content-cache")), store, json, BuildConfig.CONTENT_BASE_URL, Dispatchers.IO,
        AndroidAssetSource(context.assets),
    )

    @Provides
    @Singleton
    fun provideCommunityContent(api: ContentApi, json: Json, @ApplicationContext context: Context): CommunityContentRepository =
        CommunityContentRepository(
            api, ContentCache(File(context.filesDir, "content-cache")), json, BuildConfig.CONTENT_BASE_URL, Dispatchers.IO,
            assets = AndroidAssetSource(context.assets),
        )

    @Provides
    @Singleton
    fun provideCommunityHistory(api: ContentApi, json: Json, @ApplicationContext context: Context): CommunityHistoryRepository =
        CommunityHistoryRepository(api, ContentCache(File(context.filesDir, "content-cache")), json, BuildConfig.CONTENT_BASE_URL, Dispatchers.IO)

    /** Ministry card images: cacheDir (never backed up), our Firebase hosts only. */
    @Provides
    @Singleton
    fun provideMinistryImages(client: OkHttpClient, @ApplicationContext context: Context): MinistryImages =
        MinistryImages(client, File(context.cacheDir, "ministry-images"), BuildConfig.CONTENT_BASE_URL, BuildConfig.FIRESTORE_PROJECT_ID, Dispatchers.IO)

    /** Firestore REST for the Community vote. Same OkHttp client: no cookies, no identifying headers, no auth. */
    @Provides
    @Singleton
    fun provideFirestoreApi(client: OkHttpClient, json: Json): FirestoreApi = Retrofit.Builder()
        .baseUrl("https://firestore.googleapis.com/v1/")
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(FirestoreApi::class.java)

    @Provides
    @Singleton
    fun provideCommunityCounter(api: FirestoreApi): CommunityCounter =
        CommunityCounter(api, BuildConfig.FIRESTORE_PROJECT_ID, Dispatchers.IO)

    /** S8 Legal → App and content: the last content release fetched and the study books on the phone. */
    @Provides
    fun provideContentInfo(store: ContentStore, json: Json, @ApplicationContext context: Context): ContentInfo =
        ContentInfo(ContentCache(File(context.filesDir, "content-cache")), store, json, Dispatchers.IO)

    @Provides
    @Singleton
    fun provideBundledContent(
        @ApplicationContext context: Context,
        store: ContentStore,
        importer: BookImporter,
        json: Json,
        language: StudyLanguage,
    ): BundledContent = BundledContent(AndroidAssetSource(context.assets), store, importer, json, Dispatchers.IO, language)
}

@Module
@InstallIn(SingletonComponent::class)
abstract class ContentBindings {
    @Binds
    abstract fun bindContentStore(impl: RoomContentStore): ContentStore

    @Binds
    abstract fun bindDevotionalStore(impl: RoomDevotionalStore): DevotionalStore

    @Binds
    abstract fun bindNetworkMonitor(impl: AndroidNetworkMonitor): NetworkMonitor
}
