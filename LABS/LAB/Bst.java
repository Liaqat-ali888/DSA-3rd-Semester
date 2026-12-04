class Node {
	int data;
	Node left;
	Node right;
	Node (int data){
		this.data = data;
		this.left = null;
		this.right = null;

	}
}
class Bst{
	int idx = -1;
	Node buildTree(int nodes[]){
		idx++;
		if(nodes[idx] ==-1){
			return null;
		}
		Node newNode =new Node(nodes[idx]);
		newNode.left = buildTree(nodes);
		newNode.right = buildTree(nodes);

		return newNode;

}
void preorder(Node root){
	if(root== null){
		return;
	}
	System.out.print(root.data + " ");
	preorder(root.left);
	preorder(root.right);
}
void Inorder(Node root){
	if(root== null){
		return;
	}
	
	Inorder(root.left);
	System.out.print(root.data + " ");
	Inorder(root.right);
}
void Postorder(Node root){
	if(root== null){
		return;
	}
	
	Postorder(root.left);
	
	Postorder(root.right);
	System.out.print(root.data + " ");
}



}
class Main{
	public static void main(String arg[]){
    int nodes[] = {1,2,4,-1,-1,5,-1,-1,3,-1,6,-1,-1};
     Bst t = new Bst();
     Node root = t.buildTree(nodes);
     t.preorder(root);
     System.out.println("\ninorder");
     t.Inorder(root);
      System.out.println("\nPost order");
     t.Postorder(root);
	}
}