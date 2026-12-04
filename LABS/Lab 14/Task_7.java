import java.util.*;
class Graph {
	int vertice = 5;
	ArrayList<Integer> graph[];

	  Graph(){
		graph = new ArrayList[vertice];
		for(int i= 0 ; i<graph.length; i++ ){
			graph[i] = new ArrayList<Integer>();
		}
	}
		void addEdge(int src, int dest){
			graph[src].add(dest);
			graph[dest].add(src);
		}
		int countVertices(){
			return vertice;
		}
		int countEdge(){
			int count = 0;
		for(int i =0; i<vertice; i++){
			count+= graph[i].size();
		}
		return count/2;
		}

	}

class Main{
	public static void main(String arg[]){
		Graph g = new Graph();
		g.addEdge(0,1);
		g.addEdge(0,2);

		g.addEdge(1,3);

		g.addEdge(2,3);
		g.addEdge(3,4);
		System.out.println("\n Vertices: "+g.countVertices());
		System.out.println(" Edge: "+g.countEdge());
	}
}