/*

## Problem :
   Traditional XML Views has below challenges:
      - Too much boilerplate (xml layouts, adapters, view holdersetc.)
      - Manual UI update (on click of button , we need to update textViews manually)
      - Complex UI state (when data changes we need to ensure appropriate views updates with new values)
      - It's Imperative UI i.e. you need to tell the system HOW to update the UI.

## Jetpack compose is Android modern declarative UI toolkit that allows developers to build a native Android user interfaces using Kotlin.
     - It uses state-driven UI i.e. observable state changes , it automatically schedules the required UI updates.
     - It's a Declarative UI i.e. we tell the system WHAT the UI should look like for the current state.
       UI is a pure function of State.

##  
    XML-based UI                        Vs     Jetpack Compose
    ----------------------------------- --     -------------------------------
    Primarily imperative updates               Declarative UI
    Layouts defined in XML                     UI defined in Kotlin
    Uses View hierarchy                        Uses composition
    UI updates often performed manually        Observable state drives updates
    RecyclerView for large list                LazyColumn/ LazyRow
    View Binding or findViewById               Direct composable calls
    Prefered MainActivity: AppCompatActivity   Prefered MainActivity: ComponentActivity
    with setContentView()                      with setContent()
    
    Inheritance chain:
       Activity
        └── ComponentActivity           (androidx.activity)
             └── FragmentActivity       (androidx.fragment)
                  └── AppCompatActivity (androidx.appcompat)

    
      Aspect	            ComponentActivity	                                          AppCompatActivity
      ------------------   -------------------------------------------------------     ----------------------------------------------------------
      Core role	         Modern base activity for Jetpack components and Compose	   View-system compatibility wrapper
      ------------------
      Built-in plumbing	   Lifecycle, ViewModel store, saved state,                    Everything from ComponentActivity + FragmentActivity 
                           Activity Result APIs, and setContent {} support	            + AppCompat/action-bar support
      ------------------                     
      Footprint	         Smaller dependency surface                                  Heavier transitive footprint; 
                           (no AppCompat/Fragment required for Compose-only screens)	dropping unused AppCompat/Fragment dependencies can trim APK size
      ------------------                     
      Themes & views	      Best when styling lives in Compose/Material 3	            Needed for legacy XML Theme.AppCompat / ActionBar / Toolbar and View-based styling
               
Q: Can we Use Jetpack Compose with AppCompatActivity?
   Yes, Jetpack Compose works with both. AppCompatActivity introduces additional functionality and dependencies like Fragmentetc that compose may not need.
   So for Compose-only application, ComponentActivity	is preferred.

Q: Can ComponentActivity use xml layouts?
   Yes, however it does not automatically provide AppCompat-specific features such as supportActionBar.
   Also, if you application requires FragmentManager, you should use FragmentActivity or AppCompatActivity.
   

## Interoperability: Mixing XML and Compose

  A. Using Compose inside an XML Layout (ComposeView)
      do not need to rewrite an entire app to use Compose. They work together seamlessly!
      
      <!-- activity_main.xml -->
      <androidx.compose.ui.platform.ComposeView
        android:id="@+id/compose_view"
        android:layout_width="match_parent"
        android:layout_height="wrap_content" />

      // MainActivity.kt
      val composeView = findViewById<ComposeView>(R.id.compose_view)
      composeView.setContent {
          MaterialTheme {
            MyComposeScreen()
          }
      }

 B. Using an XML View inside Compose (AndroidView) : 
     Useful for legacy views or 3rd-party View libraries (e.g., MapView, AdView, PlayerView).

      @Composable
      fun CustomMapView() {
        AndroidView(
          factory = { context ->
            MapView(context).apply {
                onCreate(null)
            }
          },
          update = { mapView ->
            // Update view properties when state changes
          }
        )
      }
 

## Composable Function:
    - A kotlin function annotated with @Composable which allows it to participate in Compose's UI 
      composition, recomposition and efficient UI updates.
    - can call other composabel functions
    - can execute again during recomposition
    - should ideally be free of side effects.

#   Normal Kotlin Function                         Vs  Composable Function
    ---------------------------------------------- --  -------------------------------
    Declared using fun                                 Declared using @Composable fun
    Executes ordinary Kotlin logic                     Participates in Compose composition
    Can be called from regular Kotlin code             Must be called from a valid composable context (*1)
    Can return values                                  Can also return values (*2)
    Not automatically tracked for UI recomposition     Can participate in recomposition
    Used for business logic, calculations, etc         Primarily used to describe UI
    Can't call Composable function (Not w/o            Can call normal kotlin function (*3)
    entering a composable context)
       
  Note:
  -----
    *1      : APIs such as setContent establish that composable context and allows composable functions to be called from their composable lambdas.
    *2 & *3 : But use composables primarily for UI description and composition-related behaviour only.
              Keep ordinary calculations and business logic in normal Kotlin functions, domain classes or ViewModels.
      
# Modifiers Order Matters! (Top Interview Question)
    - In Compose, Modifier chain order is executed from top to bottom.
      e.g.
          // Example A: Click area INCLUDES padding
            Box(
                modifier = Modifier
                .padding(16.dp)   // 1. Applies padding first
                .clickable { }    // 2. Click target is the smaller inner area i.e outer padding is outside the clickable area.
              )

        // Example B: Click area EXCLUDES padding
          Box(
              modifier = Modifier
              .clickable { }    // 1. Click target covers whole Box
              .padding(16.dp)   // 2. Padding applied inside i.e clickable area includes the padding.
            )
            
# Recomposition :
    - Recomposition is the process by which Compose re-executes affected composable functions 
      when their observed state changes so that UI can reflect teh latest state.
    - It does not mean the entire screen is recreated.
    - It will skip unaffected composables and update only necessary portions.
    - Recomposition is not the same as redrawing the screen

#  Composition                                         Vs  Recomposition
   --------------------------------------------        --  -------------------------------------------------
   Establish initial UI composition                        Updates an existing composition
   Occurs when content first enters composition            Occurs when relevant inputs or state change
   Executes composables to build the initial structure     Re-executes affected composables
   Establishes remembered state                            Can reuse remembered state
   Creates composition groups                              Reuses and updates existing groups where possible

# Lazy Lists & Item Keys : 
    - Always use key in LazyColumn or LazyRow! and even in list
    - Without a key, inserting an item at the top of a list forces Compose to re-render every single item in the list.

    LazyColumn {
      items(
          items = userList,
          key = { user -> user.id } // ✅ Crucial for scroll performance & list animations!
      ) { user ->
        UserRow(user)
      }
    }

    
    
# remember vs rememberSaveable :
    - remember { mutableStateOf(...) }: 
        Preserves state across recompositions, but LOSES state on configuration changes (e.g., screen rotation).
    - rememberSaveable { mutableStateOf(...) }: 
        Preserves state across screen rotations and system process death using Android's SavedInstanceState Bundle.

# derivedStateOf vs remember(key)
    - remember(key) : When you want to recalculate a value only when the key changes.
      e.g.
          val filteredList = remember(query) { list.filter { ... } }

    - derivedStateOf : When a state updates frequently 
                      (e.g. scroll position), but you only want to trigger recomposition when a condition changes.
      e.g.                
          val showScrollToTop by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }    

  // BAD: Recomposes on EVERY SINGLE PIXEL scrolled!
        val showButton = listState.firstVisibleItemIndex > 0 

  // GOOD: Recomposes ONLY when firstVisibleItemIndex transitions between 0 and 1!
      val showButton by remember {
          derivedStateOf { listState.firstVisibleItemIndex > 0 }
      }     

# Stability & @Immutable / @Stable
     Compose skips recomposition for a composable if its input parameters have not changed. 
     But it can only skip if the parameter is Stable.
     
        • Stable Types: String, Int, Boolean, or classes marked @Immutable.
        
        • Unstable Types: List<T> (Standard Kotlin List interface is considered unstable 
                          by Compose compiler because it could be a MutableList under the hood!). 
  e.g.
    // BAD: Compose treats 'users: List<User>' as UNSTABLE and re-renders this component on every parent recomposition!
      @Composable
      fun UserList(users: List<User>) { ... }

    // FIX 1: Wrap in a stable data class
      @Immutable
      data class UserListState(val users: List<User>)

    // FIX 2: Use Kotlinx Immutable Collections
      @Composable
      fun UserList(users: ImmutableList<User>) { ... }      

# Side-Effects & Lifecycle :
    - A Side-Effect is any change to the state of the app that happens outside the scope of a composable function.
    
    So there are 4 Core Effect Handlers API & 4 State & Flow Bridge APIs.
    
 A) Compose Side-Effect APIs : LaunchedEffect, rememberCoroutineScope, DisposableEffect, SideEffect
                  ┌───────────────────────────────┐
                  │    Compose Side-Effect APIs   │
                  └───────────────┬───────────────┘
                                  │
         ┌────────────────────────┼────────────────────────┐
         ▼                        ▼                        ▼
  LaunchedEffect        rememberCoroutineScope      DisposableEffect
 (Runs on Composition)  (Runs on User Actions)      (Cleanup Tasks)

   1. LaunchedEffect:
        Runs a suspend function tied to the composition lifecycle. 
        Cancels and restarts if key changes.
      e.g.  
          LaunchedEffect(userId) {
            viewModel.fetchUserData(userId)
          }

  2. rememberCoroutineScope:
        Obtains a coroutine scope tied to composition to launch coroutines in response to user gestures (like button clicks).
     e.g.    
        val scope = rememberCoroutineScope()
        Button(onClick = {
          scope.launch { drawerState.open() }
        }) { Text("Open Drawer") } 

 3. DisposableEffect:
        Used for side effects that require cleanup when the composable leaves composition 
        (e.g. registering receivers, sensors, or observers).
    e.g.    
        DisposableEffect(lifecycleOwner) {
          val observer = LifecycleEventObserver { _, event -> ... }
          lifecycleOwner.lifecycle.addObserver(observer)
    
          onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer) // Cleanup!
          }
        }      
        
B) State & Flow Bridge APIs : produceState, derivedStateOf, snapshotFlow, rememberUpdatedState

# The 3 Phases of Compose & Custom Layouts :
      Compose transforms data into UI pixels through 3 Phases.
        
    1. Composition ────► 2. Layout (Measure & Place) ────► 3. Drawing
       (What to show)       (Where to place & how big)        (Render pixels)

    Expert Rule: State Reads Phase Targeting :
       Read state in the latest possible phase to avoid unnecessary work!

    // BAD: State read during COMPOSITION phase! Re-runs composition on every scroll offset change.
    Box(modifier = Modifier.offset(y = scrollState.value.dp))

    // GOOD: State read deferred to LAYOUT/DRAW phase! Skips composition & measurement entirely!
    Box(modifier = Modifier.offset { IntOffset(0, scrollState.value) })

Q1: What is Recomposition Scope?
Answer: Recomposition Scope is the smallest lambda block surrounding a state read that Compose can 
re-execute independently without re-executing parent composables.

Q2: Difference between staticCompositionLocalOf and compositionLocalOf?
Answer: compositionLocalOf: Recomposes only the content that reads the value when it changes.
        staticCompositionLocalOf: Recomposes the ENTIRE content subtree when it changes. 
        Use staticCompositionLocalOf for values that rarely change (like App Themes/Colors).
                                  
Q3: What is SubcomposeLayout and when should you avoid it?
Answer: SubcomposeLayout allows measuring one child composable first and using its measured size to compose another child dynamically (e.g. BoxWithConstraints). 
Avoid overusing it because it delays composition to the measurement phase, causing performance overhead.

Q4: How do you debug recomposition performance issues in Compose?
Answer: Use Android Studio's Layout Inspector Recomposition Counters, enable Compose Compiler Metrics 
(-Pplugin:androidx.compose.compiler.plugins.kotlin:reportsDestination=...), and look for "unstable" classes.

Q5: What is State Hoisting?
Answer: State Hoisting is a programming pattern of moving state up to make a composable 
stateless, easier to test, reusable, and single-source-of-truth driven.  

Q6: How do you optimize Compose recomposition performance?
Answer:
1. Use item keys in LazyColumn.
2. Defer state reads using lambda modifiers (e.g. .offset { ... }).
3. Use derivedStateOf for high-frequency state inputs.
4. Mark data models with @Immutable or use ImmutableList.
5. Avoid putting heavy calculations directly inside @Composable functions without remember.

Q7: What is "Unidirectional Data Flow" (UDF) in Compose vs XML?
Answer: In XML, views hold internal state (EditText stores its text, CheckBox stores its checked state), leading to state synchronization bugs. 
In Compose, state flows down from the ViewModel into the Composable, and events flow up (UI triggers callbacks, ViewModel updates state, Compose recomposes).

Q8: What is the purpose of key()
Answer: To provide stable identity for composable groups, particularly when dynamic items move.








*/
