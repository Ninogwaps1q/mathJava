
package logicfinalsystem;

import java.util.Scanner;
import java.util.*;

public class LogicFinalSystem {

    
    public static void main(String[] args) {
        
        Scanner inp = new Scanner(System.in);
        
        System.out.println("====================================");
        System.out.println("======= LOGICAL EQUIVALENCE ========");
        System.out.println("====================================");
        
        System.out.println("Operators: ~ (not), & (and), | (or), -> (implies), <-> (iff)\n");
        
        System.out.print("\nEnter Formula 1: ");
        String f1 = inp.nextLine().trim();
        
        System.out.print("\nEnter Formula 2: ");
        String f2 = inp.nextLine().trim();
        
        Set<Character> variable = exVariable(f1, f2);
        List<Character> varList = new ArrayList<>(variable);
        Collections.sort(varList);
        
        Set<Character> negate = exNegate(f1, f2);
        Set<String> subexpression = exSubexpression(f1, f2);
        
        int numVar = varList.size();
        int numRow = (int) Math.pow(2, numVar);
        
        printHeader(variable, negate, subexpression, f1, f2);
        
        boolean equivalent = true;
        for(int x = 0; x < numRow; x++){
            Map<Character, Boolean> assign = generateAssign(varList, x);
            
            boolean r1 = eval(f1, assign);
            boolean r2 = eval(f2, assign);
            
            if(r1 != r2){
                equivalent = false;
            }
            
            printRow(variable, negate, assign,subexpression, f1, f2, r1, r2);
        }
        
        System.out.println();
        System.out.println("------------------------------------");
        System.out.println(f1 + (equivalent ? " ≡ " : " ≠ ") + f2);
    }

    public static Set<Character> exVariable(String f1, String f2){
        
        Set<Character> var = new HashSet<>();
            for(char c: (f1 + f2).toCharArray()){
                if(Character.isLetter(c) && c != 'T' && c != 'F'){
                    var.add(c);
                }
            }
            
            return var;
    }
    
    public static Set<Character> exNegate(String f1, String f2){
        Set<Character> neg = new LinkedHashSet<>();
        
        String combine = f1 + f2;
        for(int x = 0; x < combine.length(); x++){
            if(combine.charAt(x) == '~' && Character.isLetter(combine.charAt(x + 1))){
                neg.add(combine.charAt(x + 1));
            }
        }
        return neg;
    }
    
    public static Set<String> exSubexpression(String f1, String f2){
        Set<String> sub = new LinkedHashSet<>();
        outputFormula(f1, sub);
        outputFormula(f2, sub);
        return sub;
    }
    
    public static void outputFormula(String formula, Set<String> sub){
        Stack<Integer> stack = new Stack<>();
        for(int x = 0; x < formula.length(); x++){
            if(formula.charAt(x) == '('){
                stack.push(x);
                System.out.println(stack);
            }else if(formula.charAt(x) == ')' && !stack.empty()){
                int start = stack.pop();
                String subs = formula.substring(start, x + 1);
                if(subs.length() > 3){
                    sub.add(subs);
                }
            }
        }
    }
    
    
    public static void printHeader(Set<Character> variable, Set<Character> negate, Set<String> subexpression, String f1, String f2){
               
        System.out.println("\n=============================================");
        for(char c: variable)
            System.out.printf("%-10s", c + "");
        
        
        for(char c: negate)
            System.out.printf("%-10s", "~" + c);
        
        
        for(String sub: subexpression)
            System.out.printf("%-10s", sub);
        
        System.out.printf("%-10s %-10s", f1, f2);
        System.out.println("");
        System.out.println("=============================================");
    }
    
    public static void printRow(Set<Character> variable, Set<Character> negate, Map<Character, Boolean> a,
            Set<String> subexpression, String f1, String f2, boolean r1, boolean r2){
        
        for(char c: variable)
            System.out.printf("%-10s", a.get(c) ? "T" : "F");
        
        for(char c: negate)
            System.out.printf("%-10s", !a.get(c) ? "T" : "F");
            
        for(String sub: subexpression){
            boolean res = eval(sub, a);
            System.out.printf("%-10s", res ? "T" : "F");
        }
        
        System.out.printf("%-10s", r1 ? "T" : "F");
        System.out.printf("%-10s", r2 ? "T" : "F");
        System.out.println("");
    }
    
    public static Map<Character, Boolean> generateAssign(List<Character> varList, int row){
        Map<Character, Boolean> a = new HashMap<>();
        int n = varList.size();
        for(int x = 0; x < n; x++){
            boolean val = ((row >> (n - x - 1)) & 1) == 0;
            a.put(varList.get(x), val);
        }
        return a;
    }
    
    public static boolean eval(String formula, Map<Character, Boolean> a){
        formula = formula.replace(" ", "");
        return evalExp(formula, a, 0, formula.length() - 1);
    }
    
    public static boolean evalExp(String formula, Map<Character, Boolean> a, int s, int e){
        while(s <= e && formula.charAt(s) == '(' && match(formula, s) == e){
            s++;
            e--;
        }
        
        if (s > e) return true;
        
        int pos = findOp(formula, s, e, "<->");
        if(pos != -1){
            return evalExp(formula, a, s, pos - 1) == evalExp(formula, a, pos + 3, e); 
        }
        
        pos = findOp(formula, s, e, "->");
        if (pos != -1){
            return !evalExp(formula, a, s, pos - 1) || evalExp(formula, a, pos + 2, e);
        }
        
        pos = findOp(formula, s, e, "|");
        if (pos != -1){
            return evalExp(formula, a, s, pos - 1) || evalExp(formula, a, pos + 1, e);
        }
        
        pos = findOp(formula, s, e, "&");
        if (pos != -1){
            return evalExp(formula, a, s, pos - 1) && evalExp(formula, a, pos + 1, e);
        }
        
        if (formula.charAt(s) == '~'){
            return !evalExp(formula, a, s + 1, e);
        }
        
        if (s == e) {
            char c = formula.charAt(s);
            if (c == 'T') return true;
            if (c == 'F') return false;
            return a.getOrDefault(c, false);
        }

        return false;
    }
    
    public static int findOp(String formula, int s, int e, String op){
        int depth = 0;
        for(int x = e; x >= s; x--){
            if(formula.charAt(x) == ')'){ 
                depth++;
            }else if(formula.charAt(x) == '('){
                depth--;
            }else if(depth ==0){
                if(op.length() == 1 && formula.charAt(x) == op.charAt(0)){
                    return x;
                }else if(op.length() > 1 && x + op.length() <= formula.length() && formula.substring(x, x + op.length()).equals(op)){
                    return x;
                }
                
            }
            
        }
        return -1;
    }
    
    public static int match(String formula, int s){
        int depth = 1;
        for(int x = s + 1; x < formula.length(); x++){
            if(formula.charAt(x) == '('){
                depth++;
            }else if(formula.charAt(x) == ')'){
                depth--;
                if(depth == 0){
                    return x;
                }
            }
        }
        return -1;
    }
}
