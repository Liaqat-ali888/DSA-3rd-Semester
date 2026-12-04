

   //Task 3 and 4
import java.util.*;
class Edge{
	int src;
	int dest;

	Edge(int s , int d){
		this.src = s;
		this.dest = d;
		

	}
}
	class Graph{
		void createGraph(ArrayList <Edge> graph[]){
			for(int i = 0; i<graph.length; i++){
				graph[i] = new ArrayList<Edge>();
			}
			graph[0].add(new Edge(0,1)); 
            graph[0].add(new Edge(0,2));

			graph[1].add(new Edge(1,0));
			graph[1].add(new Edge(1,3));

			graph[2].add(new Edge(2,0));
			graph[2].add(new Edge(2,4));

			graph[3].add(new Edge(3,1));
			graph[3].add(new Edge(3,4));

			graph[4].add(new Edge(4,2));
			graph[4].add(new Edge(4,3));
			

		}
		public void bfs(ArrayList<Edge> graph[], int v){
			Queue<Integer> q =new LinkedList<>();
			boolean vis[] = new boolean[v];
			  q.add(0);
			  while(!q.isEmpty()){
			  	int curr = q.remove();
			  	if(vis[curr] == false){
			  		System.out.print(curr + " ");
			  		vis[curr] = true;
			  		for (int i =0; i<graph[curr].size(); i++){
			  			Edge e = graph[curr].get(i);
			  			q.add(e.dest);
			  		}
			  	}
			  }


		}

// Task 4
		void dfs(ArrayList<Edge> graph[], int curr, boolean visit[]){
			System.out.print(curr + " ");
			visit[curr] = true;
			for(int i=0; i<graph[curr].size();i++){
				Edge e = graph[curr].get(i);
				if(visit[e.dest] == false){
					dfs(graph,e.dest,visit);
				}
			}
		}
	}

class Main{
	public static void main(String arg[]){
			int v =5;
		ArrayList<Edge> graph[] = new ArrayList[v];

		Graph g = new Graph();
		g.createGraph(graph); 
		g.bfs(graph,v);
		System.out.println();
		// print neighbour 2
		// for(int i =0; i<graph[1].size(); i++){
		// 	Edge e = graph[1].get(i);
		// 	System.out.println(e.src +"\t"+ e.dest + " \t" + e.wt);
		// }

		// Tast 4
		boolean vis[] = new boolean[v];
		g.dfs(graph,0,vis);

	}
}