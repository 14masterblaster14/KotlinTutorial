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
 
A) Jetpack Compose :

    The Compose lifecycle has three main stages:
      Enter Composition: A Composable is added to the UI.
      Recomposition: A Composable may execute again when its observed state changes.
      Leave Composition: A Composable is removed from the UI.
      
B) Composable Function:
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
              
C) Layouts:
   Jetpack Compose provides three fundamental layouts which are the building blocks of most Compose screens

   Layout   Purpose
   Column   Arranges children vertically
   Row      Arranges children horizontally
   Box      Places children Within the same area, allowing overlap

   Box : A Box places its children within the same area supporting alignment and overlapping content.
         Unlike Column and Row, children can overlap.

   * Spacer for spacing
   * Card creates a Material container

   Important: Column does not lazily load its children.
   For long scrolling lists, prefer LazyColumn.
      
   Arrangement :
      Arrangement controls how children are distributed along the main axis.
      For a Column, the main axis is vertical.
      For a Row, the main axis is horizontal.

   Aligment :
      Alignment controls positioning along the cross axis.
      For a Column, the cross axis is horizontal.
      For a Row, the cross axis is vertical.

   Arrangement options :
      Arrangement         Meaning
      Start            Place children at the start
      End              Place children at the end
      Center           Center children
      SpaceBetween     Distribute remaining space between children  
      SpaceAround      Distribute space around children 
      SpaceEvenly      Distribute remaining space evenly, including outer gaps 
      spacedBy (8.dp)  Apply fixed spacing between children 

D) Modifier:
     A Modifier is used to decorate, size, position, and add behavior to composable UI elements
     Modifier Order Matters as it form an ordered chain.
     Each modifier can affect how subsequent modifiers measure, position, draw, or interact with the content.
     Changing modifier order can change the UI's appearance and behavior.
     
   Compose layouts are always subject to constraints from their parents.
   Therefore, fillMaxSize() does not necessarily mean the entire physical screen.
   It means the maximum size permitted by the parent.
   
   Common modifiers :
   
   Modifier             Purpose
   --------------       -------------------------------
   padding()            Adds space around content
   size()               Requests width and height
   width()	            Sets requested width
   height()	            Sets requested height
   fillMaxWidth()	      Fills available width
   fillMaxHeight()	   Fills available height
   fillMaxSize()	      Fills available width and height
   wrapContentSize()	   Allows content-based sizing
   background()	      Draws a background
   border()	            Draws a border
   clip()	            Clips content to a shape
   clickable()	         Handles click interactions
   alpha()	            Controls transparency
   offset()	            Offsets the placement of item in container
   weight()	            Allocates space in Row or Column
   graphicsLayer()	   Applies graphics transformations

   weight(): distributes the available space among weighted children proportionally to their assigned weights. 
             It is available within Row and Column scopes. 
             weight(7f) + weight(3f) == weight(0.7f) + weight(0.3f)

   BoxWithConstraints: 
      It allows a composable to access the constraints available to its content.
      e.g.
      @Composable
      fun ResponsiveLayout() {
          BoxWithConstraints(
              modifier = Modifier.fillMaxWidth()
          ) {
              if (maxWidth < 600.dp) {
                  Column {
                      Text("Mobile Layout")
                      Text("Vertical Content")
                  }
              } else {
                  Row {
                      Text("Tablet Layout")
                      Text("Horizontal Content")
                  }
              }
          }
      }
      
   Note: For application-wide adaptive layouts, prefer appropriate window size classes and adaptive layout APIs rather than 
   relying exclusively on manually chosen width thresholds.

  * Modifiers Order Matters! (Top Interview Question)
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

   * Layout Performance Best Practices
      • Prefer LazyColumn for long lists
      • Avoid unnecessary nesting
      • Use stable keys, which help maintain item identity when lists change
      • Avoid expensive calculations during composition
      • Measure performance. 
         For real performance investigations, use: 
            Android Studio Layout Inspector, 
            Compose recomposition diagnostics, 
            Macrobenchmark, 
            Perfetto, 
            Baseline Profiles
            
   * Optimizing a complex Compose screen:
      • Profile the screen using Android Studio and Macrobenchmark.
      • Identify expensive composition, layout, or drawing work.
      • Reduce unnecessary calculations and state reads.
      • Use lazy layouts for large datasets.
      • Ensure stable item identity.
      • Simplify expensive layout operations where justified.
      • Validate improvements through repeatable measurements.
   
   * padding() vs offset()
      Padding affects layout measurement and spacing, while offset changes the final placement of an element without changing its measured size.
      
      padding()	                        Vs offset()
      Participates in measurement	         Changes placement
      Can affect measured size	            Does not change measured size
      Influences parent layout calculations	Does not cause siblings to rearrange
      Useful for spacing	                  Useful for visual positioning
      e.g.
      Column {
          Text(
              "First",
              modifier = Modifier.offset(y = 30.dp)
          )
          Text("Second")
      }
      
      Here, the first Text moves down visually, but the second Text is not automatically moved down by the same amount. 
      The two elements may overlap.
      
    * size() vs requiredSize():
         size() requests a size within parent constraints. 
         requiredSize() forces a requested measurement internally, potentially producing content that exceeds the parent’s allowed bounds.
         
      size()	                        Vs requiredSize()
      Respects incoming constraints	      Can override incoming constraints internally
      Preferred for normal layouts	      Useful for specialized sizing
      Generally predictable for parents	Can create visual overflow
      Commonly used	                     Use carefully
      
      background(): draws a color or brush behind content, optionally using a shape. 
      clip(): restricts drawing to a specified shape, including applicable descendant content.
      
   * clickable() vs combinedClickable():
      clickable()	               Vs combinedClickable()
      Handles ordinary clicks	      Supports click, long-click, double-click
      Simpler API	                  More gesture options
      Common for buttons and rows	Useful for contextual actions
      e.g.
      Text(
          text = "Long Press Me",
          modifier = Modifier.combinedClickable(
              onClick = {
                  println("Clicked")
              },
              onLongClick = {
                  println("Long Clicked")
              },
              onDoubleClick = {
                  println("Double Clicked")
              }
          )
      )
      
   * Scope-Specific Modifiers:
      Scope-specific modifiers are modifier functions available only within certain layout scopes, 
      such as RowScope, ColumnScope, or BoxScope. 
      They enable layout-specific behavior such as weight distribution and child alignment.
      
   * Custom Modifiers:
   
      fun Modifier.profileCardStyle(): Modifier {
          return this
              .clip(RoundedCornerShape(8.dp))
              .background(Color.LightGray)
              .padding(16.dp)
      }
      
      // Usage
      @Composable
      fun ProfileCard() {
          Column(
              modifier = Modifier.profileCardStyle()
          ) {
              Text("Sachin Tendulkar")
              Text("Android Architect")
          }
      }
   
   * Modifier.Node :
      It is a runtime mechanism for implementing custom modifier behavior. 
      Nodes can maintain state, participate in UI operations such as layout and drawing, and be updated or reused efficiently.
      
   * Optimizing modifier performance:
      • Identify actual performance bottlenecks.
      • Avoid unnecessary allocations in hot paths.
      • Reuse suitable modifier chains.
      • Prefer built-in modifiers.
      • Avoid expensive drawing calculations.
      • For expensive calculations, consider caching appropriate drawing objects using drawWithCache.
      • Validate improvements using profiling and benchmarks.
      
E) State Management in Jetpack Compose
   * State:
   • State is any data that can change over time and affect what the UI displays, e.g. Username, Password.
   • Conceptually UI = f(State), i.e. UI is a function of its current state.
   • Compose does not automatically observe every ordinary Kotlin variable.
   • It observes supported state mechanisms such as MutableState, and it can consume observable streams 
   such as StateFlow through appropriate collection APIs.
   
   * mutableStateOf():
   • Creates an observable mutable state holder, 
     e.g. val count = mutableStateOf<Int>(0); usage: count.value
   • Compose tracks reads of this state and can invalidate affected composition scopes when the value changes.
   
   * remember:
   • Stores a value in the composition and retains it across recompositions at the same composition location.
   • remember caches a value in the composition so it can be reused across recompositions.
   • It does not make an ordinary value observable by itself.
   e.g.
      var count by remember {
          mutableIntStateOf(0)
      }
   Here, remember retains the state holder and mutableIntStateOf provides observable integer state. 
   Updating count can trigger recomposition. The value is retained across recompositions.
   
   * mutableIntStateOf():
   • Specialized state holder for integers.
   • It avoids some boxing overhead associated with generic MutableState<Int>.
   • Likewise: 
               mutableFloatStateOf(), 
               mutableLongStateOf(),
               mutableDoubleStateOf()
   
   * remember vs rememberSaveable:
   remember	                                          Vs rememberSaveable
   Retains values during recomposition	                  Retains values during recomposition
   Does not automatically survive Activity recreation	   Can survive configuration changes
   Does not automatically survive process recreation	   Can restore after eligible process recreation
   Stores values in composition	                        Uses saveable-state infrastructure
   Supports arbitrary remembered objects	               Requires saveable values or a Saver
   
   * State vs MutableState:
   State	                     Vs MutableState
   Read-only interface	         Read-write interface
   Exposes current value	      Exposes and updates current value
   Useful for state consumers	   Useful for state owners
   Helps encapsulation	         Allows mutation
   
  * Stateful vs Stateless Composables:
     * A stateful composable manages its own state.
    e.g.  
      @Composable
      fun StatefulCounter() {
          var count by remember {
              mutableIntStateOf(0)
          }
          Button(
              onClick = {
                  count++
              }
          ) {
              Text("Count: $count")
          }
      }
      Here, the composable owns the counter state.
      • Advantages: simple, self-contained, useful for local UI behavior.
      • Limitations: state is harder to share with other components, 
                     business logic can become coupled to UI, 
                     some testing scenarios become harder.

   * A stateless composable: receives state from its parent and exposes events, making it easier to 
   reuse, test, and integrate with different state owners.
   e.g.
      // Composable
      @Composable
      fun StatelessCounter(
          count: Int,
          onIncrement: () -> Unit
      ) {
          Button(
              onClick = onIncrement
          ) {
              Text("Count: $count")
          }
      }
      
      // Parent
      @Composable
      fun CounterScreen() {
          var count by remember {
              mutableIntStateOf(0)
          }
          StatelessCounter(
              count = count,
              onIncrement = {
                  count++
              }
          )
      }
      
   * State Hoisting:
      State hoisting means moving state ownership from a child composable to a parent or another appropriate higher-level component 
      or state holder, and passing the state down with callbacks for updates.
      Benefits: reusability, testability, better separation of concerns, 
               easier state sharing, clear ownership.
      e.g.         
      // Without State Hoisting
      @Composable
      fun NameField() { // owns its state but parent cannot easily access the entered name.
          var name by remember {
              mutableStateOf("")
          }
          TextField(
              value = name,
              onValueChange = {
                  name = it
              }
          )
      }
      
      // With State Hoisting
      // Composable
      @Composable
      fun NameField(
          name: String,
          onNameChange: (String) -> Unit
      ) {
          TextField(
              value = name,
              onValueChange = onNameChange
          )
      }
      
      // Parent
      @Composable
      fun RegistrationScreen() {
          var name by rememberSaveable {
              mutableStateOf("")
          }
          NameField(
              name = name,
              onNameChange = {
                  name = it
              }
          )
      }
      Now the parent owns the state. The child only displays it and reports user events.
   
  * Unidirectional Data Flow (UDF):
    - State flows downward, and events flow upward.
    e.g.
      @Composable
      fun CounterScreen(
          count: Int,
          onIncrement: () -> Unit
      ) {
          Column {
              Text("Count: $count")
              Button(
                  onClick = onIncrement
              ) {
                  Text("Increment")
              }
          }
      }
   Here, the parent provides count and the child sends an event onIncrement(). 
   The state owner handles the event and updates the state. 
   The new state flows back to the UI.
   
   * StateFlow vs Compose State
         Both represent observable state, but they serve different purposes.
         
   Compose State: 
      integrates directly with the Compose snapshot system. 
      It is useful for local UI state.
      e.g.
         var count by mutableIntStateOf(0)
            
   StateFlow: 
      part of Kotlin Coroutines. 
      It is a hot flow that maintains a current value and emits updates to collectors. 
      It is useful for ViewModel screen state.
      e.g.
         private val _count = MutableStateFlow(0)
         val count: StateFlow<Int> = _count.asStateFlow()
         
   Compose State	               Vs StateFlow
   Compose snapshot state system	   Kotlin Coroutines Flow
   Directly observable by Compose	Requires collection in Compose
   Convenient for local UI state	   Common for ViewModel UI state
   No Flow collection needed	      Supports Flow operators
   Integrated with snapshot reads	Integrates with coroutine-based streams
   
   * collectAsState() vs collectAsStateWithLifecycle()
      collectAsState()
         • Converts Flow emissions into Compose State while the collection is active in composition.
         • Collects the flow while the composable collection is active, 
           but does not automatically stop collection based on the Android lifecycle’s STARTED/STOPPED state.
           e.g.
               val uiState by viewModel.uiState.collectAsState()
               
      collectAsStateWithLifecycle()
         • Collects a Flow or StateFlow as Compose State while respecting the Android lifecycle.
         • Collection is lifecycle-aware. By default, it occurs when the lifecycle is at least STARTED.
         • When the lifecycle falls below the required state, collection is stopped and can restart when the lifecycle becomes active again.
         • Avoids unnecessary background collection.
         • Recommended for collecting Flow-based UI state in Android Compose screens.
         e.g.
             val uiState by viewModel.uiState.collectAsStateWithLifecycle()
             
  * How does Compose know which UI needs recomposition? 
     Compose tracks reads of observable snapshot state during composition. 
     When relevant state changes, the runtime invalidates scopes that depend on it and schedules recomposition.
     
  * derivedStateOf:
      derivedStateOf creates state derived from other observable Compose state. 
      It can be useful when source state changes frequently but the derived result changes less often.
      An API that creates observable derived state and can reduce unnecessary updates when the derived result 
      changes less frequently than its inputs. 
      Don’t use derivedStateOf for every calculation.
      e.g.: a scroll-to-top button. 
      
      (1) Suppose we have a LazyColumn and want to show a button only when the user scrolls beyond the first item.
      @Composable
      fun ProductList() {
          val listState = rememberLazyListState()
          val showScrollToTop by remember {
              derivedStateOf {
                  listState.firstVisibleItemIndex > 0
              }
          }
          Box {
              LazyColumn(
                  state = listState
              ) {
                  items(100) { index ->
                      Text(
                          text = "Product $index",
                          modifier = Modifier.padding(16.dp)
                      )
                  }
              }
              if (showScrollToTop) {
                  Text(
                      text = "Scroll to Top",
                      modifier = Modifier
                          .align(Alignment.BottomEnd)
                          .padding(16.dp)
                  )
              }
          }
      }
      
   Here, The list’s scroll state may change frequently, but the derived Boolean only changes when the condition transitions between false and true. 
   This can reduce unnecessary recompositions of consumers of that derived value.
   
   * State Management Best Practices
   1.  Use ViewModel for screen-level state, 
      e.g. API response data, loading state, error state, search results, business-related screen state.
   2.  Use remember for local UI state, 
      e.g. expanded/collapsed UI, temporary selection, animation-related state, local component behavior.
   3.  Use rememberSaveable for restorable UI state, 
      e.g. search query, selected tab, simple form inputs, scroll position where supported.
   4.  Prefer immutable UI state models.
      e.g.
         // Immutable UI state model
         data class LoginUiState(
             val username: String = "",
             val password: String = "",
             val isLoading: Boolean = false,
             val errorMessage: String? = null
         )
         
   5.  Expose read-only StateFlow.
      e.g.
         // Read-only StateFlow
         private val _uiState = MutableStateFlow(
             LoginUiState()
         )
         val uiState = _uiState.asStateFlow()
         
   6.  Follow unidirectional data flow: 
         - state flows from ViewModel to UI, 
         - events flow from UI to ViewModel.
         
   7.  Avoid mutable collections that Compose cannot observe, or use immutable list values exposed through StateFlow.
   e.g.
      // (7) Use
      val items = remember {
          mutableStateListOf<String>()
      }
      // (7) Don't use
      val items = remember {
          mutableListOf<String>()
      }
      
   * Good Compose state management is primarily about choosing the correct state owner, controlling mutation, and minimizing unnecessary UI work.
   • The goal is not to put everything inside remember or everything inside a ViewModel.
   • The goal is to maintain predictable state ownership and a clear flow of data and events.
   
   * Difference between StateFlow and Compose State? 
   StateFlow is a coroutine-based observable stream, while Compose State integrates directly with Compose’s snapshot system.
   
   * How does Compose track state changes? 
   Through its snapshot state system and observation of state reads.
               
F) Recomposition :
    - Recomposition is the process by which Compose re-executes affected composable functions 
      when their relevant inputs or observed state changes so that UI can reflect the latest state.
    - It does not mean the entire screen is recreated.
    - It will skip unaffected composables and update only necessary portions.
    - Compose uses recomposition to update the UI declaratively without requiring developers to manually modify individual UI elements.
    - Recomposition is not the same as redrawing the screen

*  Composition                                         Vs  Recomposition
   --------------------------------------------        --  -------------------------------------------------
   Establish initial UI composition                        Updates an existing composition
   Occurs when content first enters composition            Occurs when relevant inputs or state change
   Executes composables to build the initial structure     Re-executes affected composables
   Establishes remembered state                            Can reuse remembered state
   Creates composition groups                              Reuses and updates existing groups where possible

* What triggers recomposition:
   • Observable state changes: when local state changes, Compose can invalidate the scope that reads it.
   • Composable parameter changes: when state defined in a parent and passed to a child composition changes, 
      the parent receives an invalidation, and the child receives the new parameter value; 
      Compose may re-execute it to display the new value.
   • StateFlow emits a new value: the collection updates Compose State. That can trigger recomposition of the affected UI.
   • Parent recomposition: the parent may recompose, but that does not necessarily mean Child() executes again. 
      Compose can skip the child if it is eligible for skipping and its relevant inputs have not changed. 
      Parent recomposition does not automatically mean every child recomposes.
      
* Recomposition scope: a restartable region of the composition that Compose can invalidate and execute again when necessary.

* Smart recomposition: Compose tries to perform only the work necessary to update the UI. 
   It refers to Compose’s ability to update affected composition scopes while skipping eligible composables whose inputs have not changed.
   
* Skipping: Compose avoids re-executing an eligible composable during recomposition when its relevant inputs are considered unchanged. 
   Skipping is an optimization. It does not mean the composable is permanently removed from the composition. 
   It means Compose can reuse its previous result rather than executing its body again.
   
   Recomposition	                        Vs Skipping
   Re-executes affected composable code	   Avoids executing eligible unchanged code
   Updates the composition	                  Reuses previous composition information
   Happens when invalidation requires work	Happens when execution can be safely avoided
   May update UI nodes	                     Avoids unnecessary composition work
   
* Strong Skipping Mode: a Compose compiler optimization feature that allows more composable functions to be skipped during recomposition. 
   It is enabled by default starting with Kotlin 2.0.20. Without Strong Skipping, composables with unstable parameters were often not eligible for skipping. 
   With it, restartable composable functions can become skippable even when they receive unstable parameters.
   
* Stable vs Unstable Parameters

   - Stable type: 
      A type is considered stable when Compose can reliably determine whether its observable behavior has changed. 
      This is an immutable data class containing stable properties, i.e. the object contains immutable properties. 
      Compose can generally infer its stability when compiled in an appropriate Compose-enabled module.
      e.g.
         data class User(
             val id: Int,
             val name: String
         )
         
         @Composable
         fun UserCard(user: User) {
             Text(user.name)
         }
         
   So, if the parent recomposes but passes an equivalent stable User, Compose can skip UserCard() 
   when the other skipping conditions are satisfied.
   
   - Unstable type: one for which Compose cannot reliably determine whether its observable behavior has changed. 
      This is a mutable data class, or an object containing a mutable property.
      e.g.
         data class User(
             var name: String
         )
   Here, the object contains a mutable property and Compose cannot assume that the property remains unchanged.
   
   **  Compose generally treats Kotlin collection interfaces such as List, Map, and Set as unstable because 
   it cannot guarantee that their implementations are immutable.
   
   Stable	                           Vs Unstable
   Changes can be reliably detected	      Changes cannot be reliably detected
   Immutable models are common examples	Mutable models and ordinary collections are common examples
   Usually compared using equality	      Strong skipping uses instance identity
   Can support efficient skipping	      Can still be skippable with strong skipping
   
   - Unstable does not mean a composable must always recompose. Modern Compose compiler behavior includes strong skipping. 
   
   - Compose compares parameters differently depending on stability:
      Parameter type	   Comparison
      Stable	         Structural equality, equals()
      Unstable	         Referential equality, ===
      
   This means unstable objects can still allow skipping if the same instances are passed.
   
*  Recomposition vs Redraw
    Recomposition : Updates the composition by re-executing affected composable functions.
    Redraw: Renders visual content again. A redraw can happen without recomposition.

   Recomposition	                           Vs Redraw
   Updates composition	                        Updates rendered pixels
   Executes composable code	                  Executes drawing operations
   Responds to composition-phase invalidations	Responds to drawing-phase invalidations
   May lead to layout or drawing	               Does not necessarily require recomposition

*  • Composition: What should be displayed? 
      e.g. composable functions describe the UI and its elements.
   • Layout: Where should it be displayed? 
      Compose measures and positions the UI elements. Layout determines width, height, position, alignment.
   • Drawing: How should it be rendered? 
      Compose renders the visual content: text glyphs, background colors, borders, images, shapes.
      
   * If only drawing-related state changes, Compose may be able to skip composition and layout. 
      This is particularly useful for animations.
   
* Common Recomposition Mistakes
   Mistake	
   1. Performing API calls directly during composition	
      Prefer: Trigger initial loading from the ViewModel when appropriate
   2. Using non-observable mutable collections	
      Prefer: Use mutable states
   3. Creating new unstable objects repeatedly	
      Prefer: For dynamic screen data, prefer immutable state values supplied by the ViewModel
   4. Reading frequently changing state too high in the UI tree.
      i.e. if the entire screen reads scroll position, that can invalidate a larger composition scope than necessary.
      Prefer: Read rapidly changing state as close as practical to the UI behavior that needs it.
      e.g.  Use derivedStateOf for meaningful derived conditions, 
            Use lambda-based modifiers for placement-related changes,
            Use drawing-phase state reads for purely visual updates.
   
*  Debug Unnecessary Recomposition

   Tool 1: Android Studio Layout Inspector
      It can show recomposition and skip counts for composables in a running application.
   Steps:
   1.  Run your Compose application.
   2.  Open Android Studio.
   3.  Open Tools → Layout Inspector.
   4.  Select the running application process.
   5.  Inspect the Compose component tree.
   6.  Observe recomposition and skip counts.
   7.  Interact with the application.
   8.  Identify components with unexpectedly frequent recomposition.
   Important: A high recomposition count does not automatically indicate poor performance. 
   A lightweight composable may recompose frequently without causing noticeable problems.
   
   Tool 2: Compose Compiler Reports
      Reports can help identify 
         stable and unstable classes, 
         restartable composables, 
         skippable composables, and 
         parameters affecting skipping eligibility. 
         
         - For projects using the Compose compiler Gradle plugin:it can be configured using:
         
   composeCompiler {
       reportsDestination =
           layout.buildDirectory.dir("compose_compiler")
       metricsDestination =
           layout.buildDirectory.dir("compose_compiler")
   }
   
   These reports are useful when investigating suspected stability-related performance issues.
   
   Tool 3: Macrobenchmark
      Use Macrobenchmark to measure real application performance, 
      e.g. startup time, scroll performance, frame timing, UI jank.
      
* Don’t optimize only for fewer recompositions. Optimize for actual user-perceived performance. 
  Google specifically warns that skipping has overhead and recommends validating performance improvements 
  using benchmarks or composition tracing.
     
*  Q. How would you investigate unnecessary recompositions in a production application?
   Answer: I would first reproduce the performance issue and measure it using Macrobenchmark or system tracing. 
   Then I would inspect the Compose hierarchy using Android Studio Layout Inspector to identify unexpected recomposition patterns. 
   I would examine state ownership, state-read locations, parameter stability, object allocation, and composable boundaries. 
   If stability appeared to be a problem, 
   I would inspect Compose compiler reports. After applying targeted changes, 
   I would repeat the benchmark to verify improvements in frame timing and responsiveness.
   
*  Q. How do you optimize a Compose screen with frequently changing state?
   Answer: I would:
   • Identify where the state is read.
   • Move unnecessary reads out of large composition scopes.
   • Use lambda-based modifiers for appropriate placement changes.
   • Use drawing-phase reads for visual-only updates.
   • Apply derivedStateOf when derived values change less frequently.
   • Avoid unnecessary object allocation.
   • Ensure correct state ownership.
   • Measure the result using profiling tools.

G) Side Effects: 
   - A Side-Effect is any change to the state of the app that happens outside the scope of a composable function.
   A side effect is an operation that affects something outside the immediate UI description produced by a composable function, 
   e.g. making an API request, showing a Snackbar, navigating to another screen, registering a BroadcastReceiver, 
   starting a coroutine, updating analytics, starting or stopping location tracking.
   
   Problem: composable functions may execute multiple times, may be skipped, may execute in different orders, 
            may have recompositions discarded, and should not be relied upon to execute exactly once. 
            Therefore, we should avoid uncontrolled side effects directly inside composable bodies.
   Solution: Jetpack Compose provides dedicated Effect APIs. 
             These allow side effects to run in a controlled way that respects the composition lifecycle.
             
   Core Effect Handlers APIs : LaunchedEffect, rememberCoroutineScope, DisposableEffect, SideEffect
   State & Flow Bridge APIs : rememberUpdatedState, produceState, snapshotFlow, derivedStateOf	
          
   API	                  Primary purpose	                                          Real-world example
   ----------------------  --------------------------------------------------------    -------------------
   Core Effect Handlers:
   LaunchedEffect	         Run suspend functions in a composition-managed coroutine	   Snackbar, animation
   rememberCoroutineScope	Launch coroutines from event handlers	                     Button click
   DisposableEffect	      Register something and clean it up	                        Lifecycle observer
   SideEffect	            Publish Compose state after successful composition	         Analytics property
   - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - -
   State & Flow Bridge:
   rememberUpdatedState	   Access latest value without restarting an effect	         Updated callback
   produceState	         Convert asynchronous data into Compose State	               External data source
   snapshotFlow	         Convert Compose State reads into Flow emissions	            Scroll analytics
   derivedStateOf	         Create derived observable state	                           Show scroll-to-top button
   
   * Important: derivedStateOf is a state API, not a side-effect API. We include it because interviewers frequently compare it with snapshotFlow.

   Core Effect Handlers: LaunchedEffect, rememberCoroutineScope, DisposableEffect, SideEffect

                                  ┌───────────────────────────────┐
                                  │    Compose Side-Effect APIs   │
                                  └───────────────┬───────────────┘
                                                  │
         ┌────────────────────────┌───────────────┼──-─────┌─────────────────┐
         ▼                        ▼                        ▼                 ▼
  LaunchedEffect        rememberCoroutineScope      DisposableEffect      SideEffect
 (Runs on Composition)  (Runs on User Actions)      (Cleanup Tasks)
 
   1) LaunchedEffect
         - Runs a suspend function tied to the composition lifecycle. 
         - Cancels and restarts if key changes.
         - Launches a coroutine associated with the lifecycle of a composable. 
         - It is useful when we need to execute suspend functions as part of UI-related behavior. 
         - It automatically launches a coroutine when it enters composition and restarts it when its keys change.
      
      // Syntax
      LaunchedEffect(key1) {
          // Suspend functions
      }
      
      // Example 1
      @Composable
      fun WelcomeScreen() {
          LaunchedEffect(Unit) { // starts coroutine
              delay(2000)
              println("Welcome message")
          }
          Text("Welcome")
      }
      
      When the composable enters composition, LaunchedEffect(Unit) starts a coroutine, which waits two seconds and prints the message. 
      If the composable recomposes and the key remains Unit, the existing effect is not restarted. If the composable leaves composition, 
      the coroutine is cancelled. If the key changes, the existing coroutine is cancelled and a new one starts.
      
      // Example 2: LaunchedEffect with a changing key
      @Composable
      fun UserDetails(userId: Int) {
          LaunchedEffect(userId) {
              println("Loading user: $userId")
              delay(1000)
          }
          Text("User ID: $userId")
      }
      When the key userId changes, Compose cancels the existing coroutine and launches a new one using the updated key.
      
   2) rememberCoroutineScope
         - Obtains a coroutine scope tied to composition to launch coroutines in response to user gestures (like button clicks).
         - Returns a coroutine scope associated with the current composition location. 
         - We commonly use it to launch coroutines in response to user interactions, such as starting an operation when 
         the user clicks a button and not automatically when the composable enters composition. 
         - It provides a composition-aware CoroutineScope that can be used to launch coroutines from callbacks such as button clicks.
         - The scope is attached to composible lifecycle, so when composible leaves composition the scope automatically cancelled 
         resulting cancelling all coroutine tied to the scope.
      e.g.
         val scope = rememberCoroutineScope()
        Button(onClick = {
          scope.launch { drawerState.open() }
        }) { Text("Open Drawer") } 

        
   *  LaunchedEffect	                           Vs rememberCoroutineScope
      ----------------------------------------- -- -----------------------------------------
      Starts coroutine when entering composition	Provides a scope to launch coroutines
      Automatically executes its block	            Does not launch anything automatically
      Restarts when keys change	                  No automatic key-based restart
      Cancelled when leaving composition	         Scope cancelled when leaving composition
      Useful for state-driven effects	            Useful for event-driven actions
      
   3) DisposableEffect
         - Used for side effects that require cleanup when the composable leaves composition 
         - Executes setup logic when it enters composition and provides an onDispose callback for cleanup. 
         - Use it when a composable needs to register an external resource or listener 
         and must clean it up when the effect leaves composition or its keys change.
         
         Useful for: lifecycle observers, broadcast receivers, event listeners, external subscriptions, 
         resource registration,sensors, or observers and cleanup.
         - Without cleanup, listeners or observers may remain registered longer than intended. 
         This can cause memory leaks, duplicate callbacks, unnecessary background work, and unexpected behavior.
         e.g.
            e.g. 
            @Comsposable
            fun MediaComposable(){
                 val context = LocalContext.current
                 DisposableEffect(Unit) {
                   val mediaPlayer = MediaPlayer.create(context, R.raw.mysong)
                   mediaPlayer.start()
             
                   onDispose {
                     mediaPlayer.stop() // Cleanup!
                     mediaPlayer.release()
                   }
                 }      
             }
             
   4) SideEffect
         - Executes its non-suspending block after every successful composition or recomposition of the scope containing it. 
         - It is useful for publishing Compose state to objects that are not managed by Compose. 
         - It is not intended for suspend functions, and should not be used for expensive work or network requests.
         e.g.
            @Comsposable
            fun ProfileScreen(userId: String, analyticsManager: AnalyticsManager)
            {
                SideEffect{
                   analyticsManager.setUserId(userId)
                }  
                Text("Profile Screen")
             }

             Here, whenever relevant composition/recomposition completed successfully only then it will call setUserId.
             - So, it won't get trigger when during entire composible lifecycle or composable in executing, recomposing when state changes, 
             skipping recomposition when input have not chaged, abandoning in-progress composition.
             - Do not use it for one-time operation, because it can execute repeatedly.
         
   State & Flow Bridge: rememberUpdatedState, produceState, derivedStateOf, snapshotFlow,
   
   5) rememberUpdatedState
         - Allows a long-running effect to access the latest value of a variable or callback without restarting the effect or existing coroutine task. 
         - It is not a side effect but a way to manage state.
         - It's not a replacement for remember or rememberSaveable.
           It's purpose is to keep long-lived effects synchronized with changing input.
           e.g.
           @Comsposable
            fun App()
            { 
               var counter = remember { mutableStateOf(0) }
               LaunchedEffect(Unit){
                   delay(2000)
                   counter.value = 10
                }  
                Counter(counter.value)
             }

            @Comsposable
            fun Counter(value: Int)
            { 
               val state = rememberUpdatedState(value)
               LaunchedEffect(Unit){
                   delay(5000)
                   counter.value = 10
                   Log.d("CHECKING", state.value.toString())
                }  
                Text(value.toString)
             }

            Here, Counter receives 0 and start waiting but meanwhile value get updated with 10 so w/o rememberUpdatedState
            it will cancel ongoing delay and restart it again. But with rememberUpdatedState it won't restart it again.
            So after first delay finiished it will directly update the latest updated value i.e. 10.
   
   6) produceState
         - Creates Compose State whose value can be updated from a coroutine. 
         - It is useful for adapting asynchronous or external data sources into Compose State. 
         - If the produced value is equivalent to the existing value under the state’s equality policy, 
         consumers do not need to recompose just because an assignment occurred.
         - We can upadate state from livedata or flow ( Instead of  manually creating a state object and launching a coroutine with 
         LaunchedEffect to update it asynchronously, produceState combines both steps and is useful for observing LiveData or Flow updates)
         - Real-world usage: external callback APIs, asynchronous resource loading, legacy data sources, coroutine-based calculations. 
         For ordinary screen data already exposed as StateFlow from a ViewModel, prefer collectAsStateWithLifecycle().
         e.g.
         @Comsposable
         fun Counter(value: Int)
         { 
            val state = produceState(initialValue = 0)
            for ( i in 1..10) {
                  delay(1000)
                  value += 1
            }  
            Text(
               text = state.value.toString() // 0 -> 1 -> 2...10
               )
         }
   
   7) derivedStateOf
         - If we have multiple states and want to combine it into single compose state
         - It is useful when the source state changes more frequently than the UI needs to update.
         - So Use it when the derived result changes less frequently than its inputs and avoiding 
         unnecessary recomposition is valuable.
         e.g.
         @Comsposable
         fun Derived()
         { 
            val tableOf = remember { mutableStateOf(5) }
            val index = produceState ( initialValue = 1 ) {
             repeat(9) {
                delay(2000)
                value += 1
             }
            }
            val message = derivedStateOf {
             "${tableOf.value} * ${index.value} = ${tableOf.value * index.value}"
            }
            Text(
               text = message.value // 5*1=5 -> 5*2=10 ->....5*10=50
               )
         }
         
    8) snapshotFlow
         - Converts reads of Compose snapshot state into a Kotlin Flow. 
         It observes snapshot state read inside its block. 
         - So this allows us to apply Flow operators like map, filter, distinctUntilChanged, debounce, collectLatest
         - It does not automatically convert every ordinary Kotlin variable into an observable Flow. Its block should be read-only.
         e.g. 
           Log only when user scrols beyond item 5

           LaunchedEffect(listState) {
           
              snapshotFlow {
              listState.firstVisibleItemIndex
              } . filter { it > 5 }
                . collect { index ->
                   Log.d( "Scroll", "Scrolled to item $index")
                   }
           }

           Here, items 0 to 5 are ignored and item 6 and above are logged.
           

   * snapshotFlow                   vs    collectAsState() 
     Compose State -> Kotlin Flow         Kotlin Flow -> Compose State
     e.g. snapshotFlow { count }          e.g. val count by viewModel.count.collectAsState()
      
   
         
   * Effect Keys
      Effect keys determine when an effect should restart.
      
      Requirement	                                 Example
      ------------------------------------------   -----------------------
      Run while composable remains in composition	LaunchedEffect(Unit)
      Restart when user changes	                  LaunchedEffect(userId)
      Restart when query changes	                  LaunchedEffect(query)
      Restart when either value changes	         LaunchedEffect(userId, query)
      
      Keys should represent the dependencies that determine the effect’s lifecycle. 
      Do not use a constant key when the operation must restart for changing inputs. 
      Also, avoid using unstable or frequently changing keys unnecessarily.
      
   * Common Side Effect Mistakes
      1.  API calls directly in composables
      2.  Wrong LaunchedEffect key
      3.  Missing cleanup
      4.  Using SideEffect for network requests
      5.  Using rememberCoroutineScope for long-running business work
      
   * Composables should be side-effect free, because they may execute multiple times, be skipped, or have recompositions discarded.
   
*  Q: Difference between SideEffect and LaunchedEffect?
   SideEffect executes synchronous work after successful composition and can run after each successful recomposition. 
   LaunchedEffect launches a coroutine when it enters composition and restarts it when its keys change.
   
*  Q: derivedStateOf vs snapshotFlow
      - Both APIs observe Compose state, but they serve different purposes. 
      - derivedStateOf creates observable Compose State derived from other state. 
      - snapshotFlow converts snapshot state reads into a Flow so changes can be processed using coroutine-based Flow operators.
   
      derivedStateOf	                     Vs snapshotFlow
      ----------------------------------- -- ----------------------------------
      Produces Compose State	               Produces Kotlin Flow
      Useful for UI decisions	               Useful for asynchronous processing
      Consumed through state reads	         Consumed through Flow collection
      Can reduce unnecessary recomposition	Supports Flow operators
      e.g.: show button	                     e.g.: scroll analytics
      
*  Q: How would you handle side effects in a large Compose application?
   In a production Compose application, 
   - I separate business operations from UI-related effects. 
   - I use ViewModel and viewModelScope for repository calls and business workflows. 
   - I use LaunchedEffect for composition-driven suspend operations, rememberCoroutineScope for UI event-driven coroutines,
   and DisposableEffect for resources requiring cleanup. 
   - For publishing Compose state to external objects, I use SideEffect. 
   - I carefully choose effect keys to control cancellation and restarting. 
   - I also ensure that transient events and durable UI state are modeled appropriately to avoid duplicate events, 
   missed events, and lifecycle-related bugs.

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
