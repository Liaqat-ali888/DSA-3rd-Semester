class Graph{
	int vertices = 5;
	int graph[][] = new int[vertices][vertices];
	void addEdge(int src, int dest){
		graph[src][dest] = 1;
		graph[dest][src] = 1;
	}
	void displtySelfLooop(){
		boolean found = false;
		for(int i = 0 ; i< vertices; i++){
			if(graph[i][i] == 1){
				System.out.println("Self loop at vertex: "+ i);
				found = true;
 			}
 			
		}
		if(found == false){
 				System.out.println("No self loop found");
 			}
	}
}
class Main {
	public static void main(String arg[]){
		Graph g = new Graph();
		 g.addEdge(0,1);
        g.addEdge(1,2);
        g.addEdge(2,2);
        g.addEdge(3,3);
        g.addEdge(3,4);
        g.displtySelfLooop();
	}
}