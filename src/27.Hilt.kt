/** 
    Hilt : 
            - Dependency Injection (DI) library for Android . build on top pf Dagger i.e. Wrapper for Dagger.
            - Plain Dagger required writing hundreds of lines of boilerplate code (custom components, subcomponents, factory builders). 
              Hilt automates all of this by providing pre-built Android lifecycle components.
            
    
    Hilt Dependencies : Add in Project level , app level gradle
  
    Hilt currently supports the following Android classes:
                                     Application (by using @HiltAndroidApp)
                                     ViewModel (by using @HiltViewModel)
                                     Activity
                                     Fragment
                                     View
                                     Service
                                     BroadcastReceiver
  
    Hilt provides the following components:
                                     Hilt component	                Injector for
  
                                     SingletonComponent	            Application
                                     ActivityRetainedComponent	    N/A
                                     ViewModelComponent	            ViewModel
                                     ActivityComponent              Activity
                                     FragmentComponent              Fragment
                                     ViewComponent                  View
                                     ViewWithFragmentComponent	    View annotated with @WithFragmentBindings
                                     ServiceComponent	            Service

A) Setup & Entry Point Annotations :
Annotation             Applied To               Purpose
------------------     ----------------------   ----------------------------------------------------------------------------
@HiltAndroidApp        Application class        Initializes Hilt at Application level 
                                                and triggers code generation for the root SingletonComponent.
@AndroidEntryPoint     Activity, Fragment,      Marks an Android class so Hilt can inject dependencies into it (Field Injection).
                       View, Service, Receiver    
@HiltViewModel         ViewModel class          Marks a ViewModel for injection so it can be retrieved using by viewModels().
@EntryPoint            interface                Used to inject dependencies into classes not supported natively by Hilt 
                                                (e.g., ContentProviders, WorkManager Workers).

B) Dependency Provider Annotations
Annotation     Applied To                      Purpose
-----------    ----------------------          ---------------------------------------------------------------
@Inject        Constructor or Field            Constructor Injection: Tells Hilt how to instantiate a class.
                                               Field Injection: Tells Hilt to populate a lateinit var field.
@Module        object or abstract class        Container for Hilt provider methods (@Provides or @Binds).
@InstallIn     @Module class                   Specifies which Hilt Component lifecycle the module belongs to 
                                               (e.g., SingletonComponent::class).
@Provides      Function in @Module             Tells Hilt how to create instances of 3rd-party library classes 
                                               using function (Retrofit, Room, OkHttpClient).
@Binds         Abstract function in @Module    Maps an Interface to its concrete Implementation 
                                               (More efficient than @Provides).

C) Scope Annotations (Memory Lifecycle):
        Scope annotations ensure Hilt reuses the same single instance as long as the parent component is alive.
Scope Annotation           Attached Component           Lifecycle / Purpose
-----------------------    ----------------------       --------------------------------------------------
@Singleton                 SingletonComponent           Lives for the entire application lifetime.
@ActivityRetainedScoped    ActivityRetainedComponent    Survives screen orientation changes (rotation).
@ViewModelScoped           ViewModelComponent           Lives as long as the ViewModel lives.
@ActivityScoped            ActivityComponent            Created on onCreate(), destroyed on onDestroy().
@FragmentScoped            FragmentComponent            Created on onAttach(), destroyed on onDestroy().
@ServiceScoped             ServiceComponent             Created on onCreate(), destroyed on onDestroy().

D) Disambiguation & Context Annotations
Annotation            Applied To                Purpose
-------------------   -----------------------   -----------------------------------------------------------
@Qualifier            Custom annotation class   Defines custom annotations to distinguish multiple bindings of the same type 
                                                (e.g., AuthRetrofit vs PublicRetrofit).
@Named("key")         Parameter / Function      String-based alternative to @Qualifier for distinguishing identical types.
@ApplicationContext   Context parameter         Pre-defined Hilt qualifier to inject the Application Context.
@ActivityContext      Context parameter         Pre-defined Hilt qualifier to inject the Activity Context.

E) Testing Annotations
Annotation          Applied To    Purpose
-----------------   ----------    ------------------------------------------------------------------------------------
@HiltAndroidTest    Test Class    Enables Hilt dependency injection in androidTest / Robolectric test classes.
@UninstallModules   Test Class    Tells Hilt to disable production modules so you can replace them with Test/Fake modules.


Usage :
 1) @HiltAndroidApp
    Placed on your Application class. It initializes Hilt and generates the root SingletonComponent.
    e.g.
             @HiltAndroidApp
             class MyApplication : Application()
             
2) @AndroidEntryPoint
    Placed on Android lifecycle classes (Activity, Fragment, Service, View) to allow field injection.
    e.g.
            @AndroidEntryPoint
            class MainActivity : ComponentActivity() {
                @Inject lateinit var analytics: AnalyticsHelper // Field Injection
            }
            
3) @Inject
    Tells Hilt how to construct a class or inject a dependency.
    e.g.
        // Constructor Injection: Tells Hilt how to instantiate GetUsersUseCase
        class GetUsersUseCase @Inject constructor(
            private val repository: UserRepository
        )

        // Field Injection
        @AndroidEntryPoint
        class MainActivity : ComponentActivity() {
            @Inject 
            lateinit var analytics: AnalyticsHelper // Field Injection
        }

4) @HiltViewModel
    Used for injecting dependencies into a ViewModel.
    
    e.g.
        @HiltViewModel
        class UserViewModel @Inject constructor(
            private val repository: UserRepository
            ) : ViewModel()
            
        Here, @HiltViewModel allows Hilt to create ViewModels with constructor-injected dependencies while 
        preserving the normal ViewModel lifecycle.

        // In Compose
        @Composable
        fun UserScreen(
            userViewModel: UserViewModel = hiltViewModel()
        ) { // UI 
        }
        
        Here, hiltViewModel() obtains a ViewModel associated with current ViewModelStoreOwner such as a navigation destination.
        
5) @Module & @InstallIn
    Used to tell Hilt how to provide dependencies that you don't own (e.g., Retrofit, Room) or Interfaces.
    e.g.
        @Module
        @InstallIn(SingletonComponent::class) // Installs module in App-level Component & it's child components
        object NetworkModule {

            @Provides
            @Singleton // Lives for the entire app lifetime
            fun provideRetrofit(): Retrofit {
                return Retrofit.Builder()
                .baseUrl("https://api.example.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
            }
        }
        
5) @Binds vs @Provides (Top Interview Question!)
   @Provides: Used for 3rd-party library classes where you write code inside a function (e.g., Retrofit.Builder().build()).
   @Binds: Used for Interfaces. It is an abstract function with no body. It is more efficient because Hilt generates less code.
   e.g.
        @Module
        @InstallIn(SingletonComponent::class)
        abstract class RepositoryModule {
            // Binds the interface UserRepository to its implementation UserRepositoryImpl
            @Binds
            @Singleton
            abstract fun bindUserRepository(
            impl: UserRepositoryImpl
            ): UserRepository
        }
        
6) @Qualifier / @Named
    Used when you have two implementations of the SAME type (e.g., Auth Retrofit vs Public Retrofit).
    e.g.
        @Qualifier
        @Retention(AnnotationRetention.BINARY)
        annotation class AuthRetrofit

        @Qualifier
        @Retention(AnnotationRetention.BINARY)
        annotation class PublicRetrofit

        // In NetworkModule:
        @Provides
        @AuthRetrofit
        fun provideAuthRetrofit(): Retrofit = ...

        @Provides
        @PublicRetrofit
        fun providePublicRetrofit(): Retrofit = ...

        // In Repository:
        class UserRepositoryImpl @Inject constructor(
            @AuthRetrofit private val retrofit: Retrofit
        )


### Complete Example   

// 0. AndroidManifest.xml : Need to define "android:name=".app.MyApplication" inside the <application> tag
     When this app launches, instantiate MY custom MyApplication class instead of Android's default generic Application class.
     If you forget android:name=".app.MyApplication" in  AndroidManifest.xml:
        • Hilt will NEVER be initialized.
        • Every Activity or Fragment marked with @AndroidEntryPoint will crash at runtime with an 
          IllegalStateException because Hilt cannot find the root dependency container!

<application
        android:name=".app.MyApplication"

// 1. App setup
@HiltAndroidApp
class MyApplication : Application()

// 2. Module setup
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton // Lives for whole app
    fun provideRetrofit(): Retrofit = Retrofit.Builder().baseUrl("...").build()
}

// 3. Interface Binding
@Module
@InstallIn(ViewModelComponent::class)
abstract class RepositoryModule {

    @Binds
    @ViewModelScoped // Lives as long as the ViewModel
    abstract fun bindRepository(impl: UserRepositoryImpl): UserRepository
}

// 4. ViewModel setup
@HiltViewModel
class UserViewModel @Inject constructor(
    private val repository: UserRepository,
    @ApplicationContext private val context: Context // Built-in Context Qualifier
) : ViewModel()

// 5. Activity Injection
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: UserViewModel by viewModels()
}
                                     
**/
