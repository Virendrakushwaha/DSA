package DSA.Tree;

public class Subtree {
    public static boolean isSubtree(TreeNode root, TreeNode subRoot) {
        if(root==null) return false;
        if(sameTree(root,subRoot))
            return true;
        return isSubtree(root.left,subRoot) || isSubtree(root.right,subRoot);
    }

    static boolean sameTree(TreeNode root, TreeNode subRoot){
         if(root==null && subRoot==null)
             return true;
        if(root==null || subRoot==null) return false;
        if(root.val!=subRoot.val) return false;
        return sameTree(root.left,subRoot.left) && sameTree(root.right,subRoot.right);
    }

    static void main() {
        TreeNode root = new TreeNode(1);
        root.left = new TreeNode(2);root.right = new TreeNode(3);
        root.left.left = new TreeNode(4);root.left.right = new TreeNode(5);
        TreeNode subRoot = new TreeNode(2);
        subRoot.left = new TreeNode(4);subRoot.right = new TreeNode(5);
        System.out.println(isSubtree(root,subRoot));
    }
}
