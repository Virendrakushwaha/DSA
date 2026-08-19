package DSA.Stack;

import java.util.Stack;

public class MinStringLength2696 {
    public static int minLength(String s) {
        Stack<Character> st = new Stack<>();
        for(int i=0;i<s.length();i++){
            if(s.charAt(i)!='B' && s.charAt(i)!='D')
                st.push(s.charAt(i));
            else{
                if(!st.isEmpty()){
                    if(s.charAt(i)=='B' && st.peek()=='A' ||
                            s.charAt(i)=='D' && st.peek()=='C')
                        st.pop();
                    else
                        st.push(s.charAt(i));
                }
                else
                    st.push(s.charAt(i));
            }

        }

        return st.size();

    }

    static void main() {
        minLength("ABFCACDB");
    }
}
