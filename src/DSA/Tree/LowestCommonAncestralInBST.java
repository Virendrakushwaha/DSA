package DSA.Tree;


 /*
   in BST ->left node is less and right node i greater than root
   if p and q value is less than root go to left
   if p and q value is greater than root go to right
   else answer will be root
 */

public class LowestCommonAncestralInBST {

    public TreeNode lowestCommonAncestor(TreeNode root, TreeNode p, TreeNode q) {

        if(root==null)
            return null;

        if(p.val<root.val && q.val<root.val)
            return lowestCommonAncestor(root.left, p, q);

        if(p.val>root.val && q.val>root.val)
            return lowestCommonAncestor(root.right, p, q);

        return root;


    }
}
