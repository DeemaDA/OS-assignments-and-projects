import java.util.Scanner;


public class scheduling {
    
    static Scanner input= new Scanner(System.in);

    static String[] processID;
    static int[] arrivalTime;
    static int[] burstTime;
    static int[] startTime;
    static int[] completionTime;
    static int[] turnAroundTime;
    static int[] waitTime;
    static int[] priority;
    static int totalTurnAroundTime=0;
    static int totalWait=0;
    static int timer=0;

    //----------------------------------------------------------------------------------------------------------------------------------------------    
    
    static void reset() {
        totalTurnAroundTime=0;
        totalWait=0;
        timer=0;
    }
    // --------------------------------------------------
    static void timeCalculation(int i){
        
    	if (i == 0) 
            startTime[i] = arrivalTime[i];
        else {
        	// test If the process arrives after the previous 
            // one completed, if true starts at arrivalTime[i]
        	startTime[i] = Math.max(arrivalTime[i], completionTime[i-1]);
        }
            waitTime[i] = startTime[i] - arrivalTime[i];
            completionTime[i] = startTime[i] + burstTime[i];
            turnAroundTime[i] = completionTime[i] - arrivalTime[i];
    }
    // --------------------------------------------------
    static void assign (int totalProcesses){
        
        processID= new String[totalProcesses];
        arrivalTime= new int[totalProcesses];
        burstTime= new int[totalProcesses];
        startTime= new int[totalProcesses];
        completionTime= new int[totalProcesses];
        turnAroundTime= new int[totalProcesses];
        waitTime= new int[totalProcesses];
        priority= new int[totalProcesses];
                
        for (int i = 0; i < totalProcesses; i++) {
            System.out.print("\nEnter process "+(i+1)+" name, arrival time, burst time and priority: ");
            processID[i]=input.next();
            arrivalTime[i]=input.nextInt();
            burstTime[i]=input.nextInt();
            priority[i]= input.nextInt();
        } 
    }
    // --------------------------------------------------
    // rearrange processes according to arraivalTime
    static void arrivalTimeArranging(int totalProcesses, boolean p) {
    	
    	for (int i = 0; i < totalProcesses; i++){
            for (int j = i+1; j < totalProcesses; j++){
                if (arrivalTime[i] > arrivalTime[j]) {
                    swap(i,j);
        }}}}
    // --------------------------------------------------     
    // swap processes info
    static void swap (int i, int j){
        
        int temp = arrivalTime[i];
        arrivalTime[i] = arrivalTime[j];
        arrivalTime[j] = temp;
        
        temp = burstTime[i];
        burstTime[i] = burstTime[j];
        burstTime[j] = temp;
        
        String t= processID[i];
        processID[i]=processID[j];
        processID[j]= t;
        
        temp = priority[i];
        priority[i] = priority[j];
        priority[j] = temp;
    } 
    // --------------------------------------------------
    // handle CPU's idle time
    static void handleIdle(int totalProcesses, int i) {
    	// check if any process is available at current timer
        boolean anyProcessReady = false;
        int minArrival = Integer.MAX_VALUE;

        for (int k = i; k < totalProcesses; k++) {
            // check if this process has arrived
            if (arrivalTime[k] <= timer)
                anyProcessReady = true;
            
            // update minArrival
            if (arrivalTime[k] < minArrival)
            	minArrival = arrivalTime[k];
        }
     // if no process ready change timer to next arrived process
        if (!anyProcessReady)
            timer = Math.max(timer, minArrival);
    }
    //------------------------------------------------------------------------------------
    
    // First Come First Serve 
    static void FCFS(int totalProcesses){
        
        //ordering according to arrive time
    	arrivalTimeArranging(totalProcesses,false);
        
        for (int i = 0; i < totalProcesses; i++)  
            timeCalculation(i);
        
        for (int i = 0; i < totalProcesses; i++){
            totalWait += waitTime[i];
            totalTurnAroundTime += turnAroundTime[i];
        }        
        printMatrix(totalProcesses);        
    }
    
    // --------------------------------------------------
    
    //Shortest Job First (non-preemative algorithm)
    static void SJF(int totalProcesses){
        
        //ordering according to arrive time
    	arrivalTimeArranging(totalProcesses, false);
        
        //start timer
        timer=arrivalTime[0];
        for (int i = 0; i < totalProcesses; i++) {

	    	// handle idle time
        	handleIdle(totalProcesses,i);
	        
	        // find shortest job (for processes that arrived)
	        int minProcess = -1;
	        int minBurst = Integer.MAX_VALUE;

	        for (int j = i; j < totalProcesses; j++) {

	        	// make sure process arrived
	        	if (arrivalTime[j] <= timer) {
	        		// test if burstTime is less than current
	                if (burstTime[j] < minBurst) {
	                    minBurst = burstTime[j];
	                    minProcess = j;
	                }
	                // if same burst time pick the one that arrived first
	                else if (burstTime[j] == minBurst)
	                    if (arrivalTime[j] < arrivalTime[minProcess])
	                        minProcess = j;
	            }
	        }
	        
	        if (minProcess != -1) 
	            swap(i, minProcess);

	        timeCalculation(i);
	        
	        totalWait += waitTime[i];
	        totalTurnAroundTime += turnAroundTime[i];
	        timer=completionTime[i];
        }
        
        printMatrix(totalProcesses);        
    }
   
    // --------------------------------------------------
    
    //Priority (non-preemative algorithm)
    static void priority(int totalProcesses){
        
        //ordering according to arrive time
    	arrivalTimeArranging(totalProcesses, true);
        
        //start timer
        timer=arrivalTime[0];
        for (int i = 0; i < totalProcesses; i++){ 
            
	    	// handle idle time
        	handleIdle(totalProcesses,i);

            // find highest priority (for processes that arrived)
            int highProcess = -1;
            int highPriority = Integer.MAX_VALUE;

            for (int j = i; j < totalProcesses; j++) {
	        	// make sure process arrived
                if (arrivalTime[j] <= timer) {
                    
                    // Check priority
                    if (priority[j] < highPriority) {
                        highPriority = priority[j];
                        highProcess = j;
                    } 
	                // if same priority pick the one that arrived first
                    else if (priority[j] == highPriority)
                        if (arrivalTime[j] < arrivalTime[highProcess])
                            highProcess = j;
                }
            }

            if (highProcess != -1) 
                swap(i, highProcess);

            timeCalculation(i);
            
            totalWait += waitTime[i];
            totalTurnAroundTime += turnAroundTime[i];
            timer=completionTime[i];
        }
        
        printMatrix(totalProcesses);        
    }
    
    //------------------------------------------------------------------------------------
    
    static void printMatrix (int totalProcesses) {
    	System.out.printf("\nPname\t Arrival-Time\t Burst-Time\t Priority\t Start-Time\tWaiting-Time\t turn-around-time\t Completion-time");
        
        for (int i = 0; i < totalProcesses; i++)
            System.out.printf("\n%s\t%5d\t\t%5d\t\t%5d\t\t%5d\t\t%5d\t\t%6d\t\t\t%6d", 
                    processID[i], arrivalTime[i], burstTime[i], priority[i],startTime[i],
                    waitTime[i], turnAroundTime[i],completionTime[i]);
        
        System.out.printf("\n\nAverage Waiting Time is:%f", (float) totalWait/totalProcesses);
        System.out.printf("\nAverage Turn Around Time is:%f", (float) totalTurnAroundTime/totalProcesses); 
    }

    //------------------------------------------------------------------------------------

    public static void main(String[] args) {

    	// to set totalTurnAroundTime, totalWait and timer to 0
    	reset();
    	// get number of processes
        System.out.print("Enter the number of processes: ");
        int totalProcesses=input.nextInt();
        assign(totalProcesses);

        // execute the three algorithms
        System.out.println("\n\n------------------ First Come First Serve ------------------");
        FCFS(totalProcesses);  
        reset();
        
        System.out.println("\n\n------------------ Shortest Job First (non-preemative algorithm) ------------------");
        SJF(totalProcesses);
        reset();
        																											
        System.out.println("\n\n------------------ Priority (non-preemative algorithm) ------------------");
        priority(totalProcesses);            
    }
}