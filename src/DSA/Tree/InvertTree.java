package DSA.Tree;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/*Input: root = [1,2,3,4,5,6,7]

Output: [1,3,2,7,6,5,4]*/

public class InvertTree {
    public TreeNode invertTree(TreeNode root) {
        if(root==null)
            return root;
        List<List<TreeNode>> result = new ArrayList<>();
        Queue<TreeNode> qu = new LinkedList<>();
        qu.add(root);

        while(!qu.isEmpty()){

            TreeNode node = qu.poll();
            TreeNode temp = node.left;
            node.left=node.right;
            node.right=temp;

            if(node.left!=null)
                qu.offer(node.left);
            if(node.right!=null)
                qu.offer(node.right);

        }

        return root;

    }
}
