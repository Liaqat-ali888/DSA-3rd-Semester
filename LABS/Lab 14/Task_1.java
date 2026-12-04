class Edge{
	int src;
	int dest;
	Edge(int s, int d){
		this.src = s;
		this.dest = d;

	}
}
class Graph{
	int vertices =5;
	int graph[][]  = new int[vertices][vertices];
	void addEdge(int src , int dest){
      if(src < 0 || src >= vertices || dest < 0 || dest >= vertices){
      	System.out.println("invalid vertex");
      	return ;

      }
      graph[src][dest] =1;
      graph[dest][src] = 1;
	}

	void removeEdge(int src , int dest){
      if(src<0 || src>=vertices || dest < 0 || dest>=vertices){
      	System.out.println("invalid vertex");
      	return ;

      }
      graph[src][dest] =0;
      graph[dest][src] = 0;
	}
	void display(){
		for(int i =0; i< vertices ; i++){
			for(int j =0; j<vertices;j++){
				System.out.print(graph[i][j] + " ");
			}
			System.out.println();
		}
	}
}
class Main {
	public static void main(String arg[]){
		Graph g = new Graph();
		g.addEdge(0,1);
		g.addEdge(0,2);

		g.addEdge(1,3);

		g.addEdge(2,3);
		g.addEdge(3,4);

		g.display();

	}
}