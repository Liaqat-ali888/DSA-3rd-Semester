package lifelink;

public class InventoryBST {
    private TreeNode root;

    private String makeKey(String group, String city) {
        return TextUtil.upper(group) + "|" + TextUtil.upper(city);
    }

    public void insert(String group, String city, Stock stock) {
        root = insertNode(root, makeKey(group, city), stock);
    }

    private TreeNode insertNode(TreeNode node, String key, Stock stock) {
        if (node == null) return new TreeNode(key, stock);
        int compare = key.compareTo(node.key);
        if (compare < 0) node.left = insertNode(node.left, key, stock);
        else if (compare > 0) node.right = insertNode(node.right, key, stock);
        else node.stock = stock;
        return node;
    }

    public Stock search(String group, String city) {
        TreeNode current = root;
        String key = makeKey(group, city);
        while (current != null) {
            int compare = key.compareTo(current.key);
            if (compare == 0) return current.stock;
            if (compare < 0) current = current.left;
            else current = current.right;
        }
        return null;
    }
}
