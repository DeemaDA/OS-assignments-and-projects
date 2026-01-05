import java.util.Scanner;
import java.util.Queue;
import java.util.LinkedList;

public class page_replacement {
	
	static Scanner input= new Scanner (System.in);
	static int[] pages;
	static int[] frames;
	static Queue<Integer> q = new LinkedList<>();
	
	// -------------------------------------------------------------
	
	static void getPages (int pn) {
		
		// array to store pages to be processed
		pages= new int[pn];
		System.out.print("Type a string of pages number (avoid adding 0): ");
		
		for (int i=0; i<pn; i++) 
			pages[i] = input.nextInt();
	}
	
	// -------------------------------------------------------------
	
	static void getFrames(int fn) {
		frames = new int[fn];
	}
	// -------------------------------------------------------------

	// print header of the algorithms
	static void header(int n) {
		
		for (int i=0; i<n; i++) 
			System.out.print(pages[i]+"  ");
		
		printDashes();
		
		System.out.print("PAGES|");
		for (int i=0; i<frames.length; i++)
			System.out.print("\tf"+(i+1));
		
		printDashes();
	}
	// -------------------------------------------------------------
	
	// shows tracing / matrix
	static void printRow(int pageIndex) {
		
		System.out.print("  "+pages[pageIndex]+"  |");
		
		for (int i=0; i<frames.length; i++)
			if(frames[i]!=0)
				System.out.print("\t"+frames[i]);
		
		System.out.print("\n");
	}
	
	// -------------------------------------------------------------
	
	static void printDashes() {
		String dashes = "-".repeat(50);
        System.out.println("\n"+dashes);
	}
	
	// -------------------------------------------------------------

	// to remove a page from the frames
	static void swapRemoved(int oldPage, int newPage) {
		
		for(int i=0; i<frames.length; i++) 
			if(oldPage==frames[i]) {
				frames[i]=newPage;
				break;
			}
	}
	
	// -------------------------------------------------------------
	
	static void resetFrames () {
		for (int i=0; i<frames.length; i++)
			frames[i]=0;
	}
	// -------------------------------------------------------------
	
	// for LRU
	static int lruSearch (int indexOfPage) {

		int i=0;		
		// search for LRU page[j] in frames to remove
		for (i=0;i<frames.length;i++) {			
			if(frames[i]==pages[indexOfPage-frames.length]) 
				break;
		}
		
		// index of page in frames to be removed 
		return i;
	}
	
	// -------------------------------------------------------------
	
	// for optimal
	static int furthestPage (int currentPage) {
		
		int[] occureIn=new int[frames.length];
		int counter; // distance of pages
		int i;
		// record the distance of each frames's possible occurence in future pages
		for( i=0; i<frames.length; i++) {
			counter=0;
			for(int j=currentPage; j<pages.length; j++)
				if(frames[i]==pages[j]) {
					occureIn[i]=counter;
					break;
				}
				else
					counter++;
		}
		
		// get the furthest page (large occureIn number)
		int max= -1;
		int maxIndex=-1;
		for(i=0; i<occureIn.length; i++)
			if (max<occureIn[i] || occureIn[i]==0) {
				max=occureIn[i];
				maxIndex=i;
			}
		
		// index of page in frames to be replaced
		return maxIndex;
	}
	
	// -------------------------------------------------------------------------------------------------------------------------------

	static void FIFO () {
		
		int j, pageFault=0;
		boolean match, isEmpty;
		
		// first loop for pages
		for (int i=0;i<pages.length;i++) {
			
			match=false;
			isEmpty=false;
			
			// second loop for frames
			for (j=0; j<frames.length; j++) {
				// check if empty
				if(frames[j]==0) {
					isEmpty=true;
					break;
				}
				// check if page[i] is already in frames
				else if (pages[i]==frames[j]) {
					match=true;
					break;
				}
			}
			// if frames[j] empty then add page
			if(isEmpty) {
				frames[j]=pages[i];
				q.add(frames[j]);
				// increment fault since it is added now 
				pageFault++; 
			}
			// if no match in frames then add page by removing an old one
			else if (!match) {
				int removed = q.remove();
				// swap removed with new
				swapRemoved(removed, pages[i]);
				q.add(pages[i]);
				pageFault++;
			}
			
			printRow(i);
		}
		printDashes();
		System.out.print("FIFO's Page Fault is "+pageFault);
		printDashes();
	}
	
	// -------------------------------------------------------------

	static void LRU () {
		
		int j, pageFault=0;
		boolean match, isEmpty;
		
		for (int i=0;i<pages.length;i++) {
			match=false;
			isEmpty=false;
			
			for (j=0; j<frames.length; j++) {
				if(frames[j]==0) {
					isEmpty=true;
					break;
				}
				else if (pages[i]==frames[j]) {
					match=true;
					break;
				}
			}

			if(isEmpty) {
				frames[j]=pages[i];
				pageFault++; 
			}
			
			else if (!match) {
				// get a suitable page to remove
				int removed=lruSearch(i);
				swapRemoved(frames[removed], pages[i]);
				pageFault++;

			}
			
			printRow(i);
		}
		printDashes();
		System.out.print("LRU's Page Fault is "+pageFault);
		printDashes();
	}
	
	// -------------------------------------------------------------

	static void optimal() {
		
		int j, pageFault=0;
		boolean match, isEmpty;
		
		for (int i=0;i<pages.length;i++) {
			
			match=false;
			isEmpty=false;
			
			for (j=0; j<frames.length; j++) {
				if(frames[j]==0) {
					isEmpty=true;
					break;
				}
				else if (pages[i]==frames[j]) {
					match=true;
					break;
				}
			}
			
			if(isEmpty) {
				frames[j]=pages[i];
				pageFault++; 
			}

			else if (!match) {
				// get a suitable page to remove
				int removed=furthestPage(i);
				swapRemoved(frames[removed], pages[i]);
				pageFault++;
			}
			
			printRow(i);
		}
		printDashes();
		System.out.print("Optimal's Page Fault is "+pageFault);
		printDashes();
	}
	
	// -------------------------------------------------------------------------------------------------------------------------------

	public static void main (String[] args) {
		
		System.out.print("What is the number of pages? ");
		int pn= input.nextInt();
		getPages(pn);
		
		System.out.print("What is the number of frames? ");
		int fn= input.nextInt();
		getFrames(fn);
		
		System.out.println("\n\n*************** First In First Out ***************\n");
		header(pn);
		FIFO();
		resetFrames();
        
		System.out.println("\n\n*************** Least Recently Used ***************\n");
		header(pn);
		LRU(); 
		resetFrames();
		
		System.out.println("\n\n***************	Optimal Replacement ***************\n");
		header(pn);
		optimal(); 
	}
}