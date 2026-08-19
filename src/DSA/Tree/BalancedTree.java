package DSA.Tree;

public class BalancedTree {
    public boolean isBalanced(TreeNode root) {

        if(root==null)
            return true;
//method to find height of left /right subtrees
        int lh = treeHeight(root.left);
        int rh = treeHeight(root.right);
        if(Math.abs(lh-rh)>1)
            return false;

        return isBalanced(root.left) && isBalanced(root.right);
    }

    int treeHeight(TreeNode root){
        if(root==null)
            return 0;

        return Math.max(treeHeight(root.left),treeHeight(root.right))+1;
    }
}
