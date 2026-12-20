/*
*    Coroutines:

		- Coroutines are light weight process workers 
		- One thread can have multiple coroutines 
		
		THREAD 1 |---> job_1 (coroutine_1)
		|---> job_2 (coroutine_2)
		|---> job_3 (coroutine_3)
		|---> job_4 (coroutine_3)
		|       :
		|---> job_n (coroutine_n)

		e.g. 
			  val job = viewModelScope.launch {
			  				delay(10,000)
							println("Completed")
							}
			job.cancel()				
		
		Coroutine works in scope i.e. we need to group the coroutines so that we can handle them in a better way and avoid leaks.

		Syntax : 
				CoroutineScope(coroutineContext).coroutineBuilder {
					// coroutine code
					}
			where,
				CoroutineScope	 -> where coroutine lives
				coroutineContext -> Dispatcher + Job + other metadat
				Dispatcher	-> which ythread to use 
				Job	->	lifecycle / cancellation
				coroutineBuilder -> coroutine builder functions (launch/async)
				{} -> coroutine body i.e. work to be performed
		
		
		Types of Coroutine Scopes:
		|---> GlobalScope 	 : It lives till the application is running and rarely used in android.
		|---> viewModelScope : Its a coroutine scope tied to a ViewModel so that when ViewModel destroyed then it will cancel all the coroutines/Job running within this scope.
		|---> lifecycleScope : Its a coroutine scope tied to the Activity/Fragment lifecycle so that when corresponding activity/ fragment gets destroyed then it will cancel all the coroutines/Job running within this scope.
		|---> viewLifecycleOwner.lifecycleScope : best for Fragment view-bound work.
				-- viewLifecycleOwner.repeatOnLifecycle : It will stops collection when UI is not visible; restarts when visible again
								e.g.
										lifecycleScope.launch(Dispatchers.Main) {	delay(5000)	}
										lifecycleScope.launchWhenCreated { }
										lifecycleScope.launchWhenStarted { }
										lifecycleScope.launchWhenResumed { }

										viewLifecycleOwner.lifecycleScope.launch {
										   viewLifecycleOwner.repeatOnLifecycle (Lifecycle.State.STARTED) {
										   		viewmodel.uiState.collect { render(it) }
											}
										}	
										
		# CoroutineScope : It's an interface. Manually created scopes.
		# coroutineScope : Its a suspend function which will create child scope and gives the guarantee to complete all the task of child scope before returning the value.
										
		Dispatchers (Context)
		|---> Main 		: For main thread / UI thread i.e. while interaction with UI
		|---> Default 	: For heavy computational work processing i.e. intensive CPU task sorting large data, parsing large json
		|---> IO 		: For background thread i.e. I/O operations, DB, network, file operations
		|---> Unconfined : 	runs in current thread but if it is suspended and resumed it will run on suspending function's thread.
							Use it with at most care, and mostly use for testing
							
		Note : Best practice to start coroutines on main thread and switch to other thread
		
		Jobs : We can run/tagged multiple jobs in a particular Coroutine scope.
		
		Coroutine Builders:
		|--->   launch      :   It's basic builder and doesn't block current thread. It needs scope.
								It returns instance of job,which can be used as a ref to the coroutine.
								We use this for coroutines that doesn't have any result as the return value.
								It basically starts coroutine without returning a result.Returns a Job.
								e.g. var job = CoroutineScope(Dispatchers.IO).launch { }
								
		|--->   async       :   It launches new coroutine w/o blocking current thread.
								It returns instance of Deferred<T> and need to invoke await() to get the value.
								It needs parent coroutine. It doesn't block parent coroutine. But if "await" is called then it blocks.
								We use this for coroutines that does have any result as the return value.
								It starts a coroutine with a result.Result available via await().
								e.g. var deferred = CoroutineScope(Dispatchers.IO).async { }

		#   The main difference between launch() and async() is that the first one doesn’t allow to obtain a value returned by its coroutine block, 
			while the second one allows the block to return a value that can be used outside the coroutine.
		
		|--->   Produce 	:   It's for coroutines which produce a stream of elements and returns an instance of ReceiveChannel Block current thread to run coroutines. 
								So don't use it.

		|--->   runBlocking : 	Block current thread to run this coroutines and returns a result of type T. 
								So don't use it. Mostly used for testing.
		
		Coroutine Methods:
		|--->   withContext : 	It switches the coroutine context and returns a result. 
								It does not create a new Job.

		
		Suspended Functions:    A suspending function doesn't block a thread but only suspend the coroutine itself.
								The thread is returned to the pool while the coroutine is waiting and when waiting is done
								the coroutine resumes on the free thread in the pool.
								We can call/invoke suspending function from either a coroutine block or
								from another suspending function only.
		e.g.                withContext
							withTimeout
							withTimeoutOrnull
							join
							delay
							await
							supervisorScope
							coroutineScope
							
		# Job Vs Deferred 
			- Job returns no value
			- Deferred<T> extends Job
			- A Deferred is a Job instance which returns a result
		
		# We can convert the callbacks to coroutine
		
		# Structured Concurrency :  It is set of language features and best practises introduced for kotlin coroutines to avoid leaks and manage them productively.
		
		  
		The Deferred interface defines a coroutine job that returns a result value (Deferred inherits from Job).
		The Deferred interface includes a method called await(), which causes your code to wait without blocking
		until the value is ready, and then that value is returned.	

		# suspend function : 
			-	It is a kotlin function that can pause and resume later without blocking the thread while suspended. 
			-	It can suspend, but it does not have to suspend every time it runs.
			-	It can be called from another suspend function or coroutine but can't be called directly from ordinary function.
			-	It does not automatically create a coroutine, switch threads, or make blocking code non-blocking
			- 	Execution context comes from the caller unless explicitly changed, and calls remain sequential unless concurrency is introduced.


		#	Feature					Purpose
			------------			--------------------------------------
			suspend fun				Define a function that can suspend
			launch					Start a coroutine and return a Job
			async					Start a coroutine and return a Deferred
			withContext				Execute a block in another context and await its result


		#		delay() 						Vs 			Thread.sleep()
				---------------								--------------------------------------
			-	Suspend the coroutine						Blocks the thread
			-	Thread can perform other work 				Thread cannot perform other work	
			-	Cooperates with coroutine cancellation		Does not automatically cooperate with coroutine cancellation
			

		
*           Difference between join and await.
* 	join waits for completion of launch.   await looks for the returned result.
*/

import kotlinx.coroutines.experimental.CommonPool
import kotlinx.coroutines.experimental.async
import kotlinx.coroutines.experimental.delay
import kotlinx.coroutines.experimental.runBlocking


### // Normal Raw Way (avoid) :

	private var coroutineScope : CoroutineScope = CoroutineScope( Dispatchers.Main + SupervisorJob())

	btn.setOnClickListener {

		// CoroutineScope(Dispatchers.Main).launch {		// Independed coroutine scope, so need to give job to cancel it
		coroutineScope.launch {								// Independed coroutine scope with 
			//val result = doSomeCalculations()	// It will blcok Main thread
			val result = withContext(Dispatchers.Default){
				doSomeCalculations()
			}
			// Display result
		}
	}

	override fun onDestroy() {
		coroutineScope.cancel() // Need to hadle custom coroutine scopes to manage it manually as it is not lifecycle aware. So memory leak can happen
	}


# So better and recommended is to use lifecycle aware scopes 
	i.e. lifecycleScope.launch { }


### // Join 
	override fun onCreate(..) {
			saveUserLogs()
	}
	fun saveUserLogs(){
		CoroutineScope(Dispatcher.IO).launch {
			Log.d("Saving started...")
			dalay(3000)
			Log.d("Saving done!")
		}
		Log.d("User logs saved")
	}
	O/P : 
			User logs saved
			Saving started...
			Saving done!
	// This happens because it started Saving activity on other non blocking thread and it will continue executing next code.

	// If you want a sequential execution then  we need to control it using Job instance =>

	override fun onCreate(..) {
		lifecycleScope.launch {
			saveUserLogs()
		}
	}
	suspend fun saveUserLogs(){
		val job = CoroutineScope(Dispatcher.IO).launch {
			Log.d("Saving started...")
			dalay(3000)
			Log.d("Saving done!")
		}
		job.join() // It will wait to get above job completed and then it will execute further code
		Log.d("User logs saved")
	}
	O/P : 
			Saving started...
			Saving done!
			User logs saved

### // async .. await()
	
	override fun onCreate(..) {
		lifecycleScope.launch {
			fetchUserProfile()
		}
	}
	suspend fun fetchUserProfile(){
		val userDeferred = CoroutineScope(Dispatcher.IO).async {	// it's a Deferred<String>
			Log.d("Fetching user profiles...")
			dalay(3000)
			"MasterBlaster"		// It will return string 
		}
		Log.d("Doing other work")
		val userName = userDeferred.await()
		Log.d("Fetched UserName : $userName")
	}

	O/P : 
			Doing other work
			Fetching user profiles...
			Fetched UserName : MasterBlaster
###

fun main(Args: Array<String>) = runBlocking {

    println("Start of execution")

    //val x = launch(CommonPool){
    val x = async(CommonPool) {
        delay(4000)
        helloSuspend()
        println("inside launch")
    }

    x.await()
    println("Finished")
    // x.join()

    run {
        println("Inside run")
    }


}

suspend fun helloSuspend() {
    println(" This is Suspending function")
}


