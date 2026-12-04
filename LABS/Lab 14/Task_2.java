import java.util.*;
class Edge {
	int src;
	int dest;
	Edge(int s, int d){
		this.src = s;
		this.dest = d;

	}
}
class Graph {
	int vertices = 5;
	ArrayList<Integer>[] graph;

	Graph(){
		graph = new ArrayList[vertices];
		for(int i =0; i<vertices; i++){
			graph[i] = new ArrayList<Integer>();

		}
	}
	void addEdge(int src, int dest){
		if(src<0 || src >= vertices || dest < 0 || dest>= vertices){
			System.out.println("invalid");
			return;
		}
		if(!graph[src].contains(dest)){
		graph[src].add(dest);
	}
      if(!graph[dest].contains(src)){
		graph[dest].add(src);
	}
	}
	 void removeEdge(int src, int dest) {

        if (src < 0 || src >= vertices ||
            dest < 0 || dest >= vertices) {
            System.out.println("Invalid vertex!");
            return;
        }

        graph[src].remove(Integer.valueOf(dest));
        graph[dest].remove(Integer.valueOf(src));
    }
    void displayGraph() {
        System.out.println("Adjacency List:");
        for (int i = 0; i < vertices; i++) {
            System.out.print(i + " -> ");
            for (int j = 0; j < graph[i].size(); j++) {
                System.out.print(graph[i].get(j) + " ");
            }

            System.out.println();
        }
    }
}

class Main {
    public static void main(String arg[]) {

        Graph g = new Graph();
        g.addEdge(0, 1);
        g.addEdge(0, 2);
        g.addEdge(1, 3);
        g.addEdge(2, 3);
        g.addEdge(3, 4);

        g.displayGraph();
    }

}