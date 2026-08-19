package DSA.Tree;

/**
 * Lowest Common Ancestor of a Binary Search Tree.
 *
 * Given a BST and two nodes p and q, return their LCA.
 * In a BST: left < root < right, so we can walk down from the root:
 * - both values &lt; current → go left
 * - both values &gt; current → go right
 * - otherwise current splits p and q (or is one of them) → LCA
 */
public class LCA_BST {

    /** Iterative O(h) time, O(1) space. */
    public TreeNode lowestCommonAncestor(TreeNode root, TreeNode p, TreeNode q) {
        TreeNode curr = root;
        while (curr != null) {
            if (p.val < curr.val && q.val < curr.val) {
                curr = curr.left;
            } else if (p.val > curr.val && q.val > curr.val) {
                curr = curr.right;
            } else {
                return curr;
            }
        }
        return null;
    }

    /** Recursive O(h) time, O(h) stack space. */
    public TreeNode lowestCommonAncestorRecursive(TreeNode root, TreeNode p, TreeNode q) {
        if (root == null) {
            return null;
        }
        if (p.val < root.val && q.val < root.val) {
            return lowestCommonAncestorRecursive(root.left, p, q);
        }
        if (p.val > root.val && q.val > root.val) {
            return lowestCommonAncestorRecursive(root.right, p, q);
        }
        return root;
    }

    public static void main(String[] args) {
        //        6
        //       / \
        //      2   8
        //     / \ / \
        //    0  4 7  9
        //      / \
        //     3   5
        TreeNode root = new TreeNode(6);
        root.left = new TreeNode(2);
        root.right = new TreeNode(8);
        root.left.left = new TreeNode(0);
        root.left.right = new TreeNode(4);
        root.right.left = new TreeNode(7);
        root.right.right = new TreeNode(9);
        root.left.right.left = new TreeNode(3);
        root.left.right.right = new TreeNode(5);

        LCA_BST sol = new LCA_BST();
        TreeNode p = root.left;              // 2
        TreeNode q = root.right;             // 8
        System.out.println(sol.lowestCommonAncestor(root, p, q).val); // 6

        p = root.left;                       // 2
        q = root.left.right;                 // 4
        System.out.println(sol.lowestCommonAncestor(root, p, q).val); // 2

        p = root.left.right.left;            // 3
        q = root.left.right.right;           // 5
        System.out.println(sol.lowestCommonAncestorRecursive(root, p, q).val); // 4
    }
}
