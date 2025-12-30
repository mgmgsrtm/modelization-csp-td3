package IAtd3;

import java.util.*;

public class Iatd3b {

	
	// 色の明るさ（小さいほど明るい）
    static final Map<String, Integer> brightness = new HashMap<String, Integer>();
    static {
        brightness.put("a", 1);
        brightness.put("b", 2);
        brightness.put("c", 3);
        brightness.put("d", 4);
    }

    // 変数名（パーツ）
    static final List<String> variables = Arrays.asList("1", "2", "3", "4", "5", "6");

    // ドメイン（各変数のとりうる色）
    static final Map<String, List<String>> domains = new HashMap<String, List<String>>();
    static {
        domains.put("1", Arrays.asList("a"));
        domains.put("2", Arrays.asList("a","b","c","d"));
        domains.put("3", Arrays.asList("b","c","d"));
        domains.put("4", Arrays.asList("b","c","d"));
        domains.put("5", Arrays.asList("c"));
        domains.put("6", Arrays.asList("b","c"));
    }
    
    static List<String> orderVariables() {

        // 制約数 (問題に合わせて手動定義　ここでは制約が多い順を使用)
        Map<String, Integer> constraintCount = new HashMap<String, Integer>();
        for (String v : variables) {
            if (v.equals("2")) { // 車体：制約が最も多い
                constraintCount.put(v, 4);
            } else if (v.equals("3") || v.equals("4")) {
                constraintCount.put(v, 1);
            } else { // その他も 1 とする
                constraintCount.put(v, 1);
            }
        }

        // コピーして並べ替え
        List<String> ordered = new ArrayList<String>(variables);

        Collections.sort(ordered, new Comparator<String>() {
            public int compare(String x, String y) {
                double scoreX = domains.get(x).size() / (double) constraintCount.get(x);
                double scoreY = domains.get(y).size() / (double) constraintCount.get(y);
                return Double.compare(scoreX, scoreY);
            }
        });
        return ordered;
    }
    
    
    //backtracking  assingmentは最初の段階では空のMap。どのパーツが何色かを格納する
    static void backtrack(List<String> varOrder, Map<String, String> assignment){
        if (assignment.size() == variables.size()) { // cas de base
            // 全て割り当て → solutionsという、解のリストを全て格納するリストにassignmentの内容をコピーの上保存
            solutions.add(new HashMap<String, String>(assignment));
            return;
        }
        // 次の変数を選ぶ
        String var = varOrder.get(assignment.size());
        List<String> dom = domains.get(var); //まだ割り当てていない変数を順番に選んでいる
        for (String value : dom) {
            assignment.put(var, value);
            if (consistent(assignment)) {
                backtrack(varOrder, assignment);
            }
            //ifが当てはまらなかった（制約違反）の時に次の優先順位のvariableを選ぶ前に、現在の割り当てを削除
            assignment.remove(var);
        }
        //答えがなかった場合、　returnで何か返す必要がある？  
    }
    
    
    
    

//verifier contraint 
    static boolean consistent(Map<String, String> a) {

        // 制約1：車体 = ドア = ボンネット
        if (a.containsKey("2")) {
            String body = a.get("2");

            if (a.containsKey("3") && !a.get("3").equals(body)) return false;
            if (a.containsKey("4") && !a.get("4").equals(body)) return false;
        }

        // 制約2：明るさ制約
        // 1,5,6 は 2 より明るい
        if (a.containsKey("2")) {
            int bBody = brightness.get(a.get("2"));

            if (a.containsKey("1")) {
                if (brightness.get(a.get("1")) >= bBody) return false;
            }
            if (a.containsKey("5")) {
                if (brightness.get(a.get("5")) >= bBody) return false;
            }
            if (a.containsKey("6")) {
                if (brightness.get(a.get("6")) >= bBody) return false;
            }
        }

        return true;
    }
    
    
    
    
    
    // 解を格納するリスト
   static List<Map<String, String>> solutions = new ArrayList<Map<String, String>>();

    public static void main(String[] args) {

        Map<String, String> assignment = new HashMap<String, String>();

        List<String> orderedVars = orderVariables();

        backtrack(orderedVars, assignment);

        // 結果表示
        int i = 1;
        for (Map<String, String> sol : solutions) {
            System.out.println("解 " + (i++) + "： " + sol);
        }
    }
}
