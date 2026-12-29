"""Runs the handbook's Java and C++ templates against hand-computed answers. (The Python ones run in every content build.)"""
import json, os, pathlib, subprocess, tempfile
ROOT = pathlib.Path(__file__).resolve().parent.parent
H = {b["id"]: b for b in json.loads((ROOT / "app/src/main/assets/content/handbook.json").read_text())}
V, VL = "vector<int>", "vector<long long>"
G4 = "{{1},{0,2},{1},{}}"; JG4 = "L(L(1),L(0,2),L(1),L())"
CPP = {
"backtracking": "A(subsets({1,2,3}).size()==8); A(subsets({}).size()==1);",
"bitmask-subsets": "auto s=subsetSums({1,2,4}); A(s.size()==8&&s[7]==7&&s[5]==5); A(submasks(5)==V({5,4,1,0}));",
"bellman-floyd": "auto d=bellmanFord(3,{{0,1,4},{0,2,5},{2,1,-3}},0); A(d[1]==2&&d[2]==5); vector<VL> w={{0,3,INF},{INF,0,1},{2,INF,0}}; floydWarshall(w); A(w[0][2]==4&&w[1][0]==3);",
"bfs": "A(distances(%s,{0})==V({0,1,2,-1})); A(distances(%s,{0,2})==V({0,1,0,-1}));" % (G4, G4),
"dfs-components": "auto c=componentLabels(%s); A(c[0]==c[1]&&c[1]==c[2]&&c[3]!=c[0]);" % G4,
"dijkstra": "auto d=dijkstra({{{1,4},{2,1}},{},{{1,2}},{}},0); A(d[1]==3&&d[2]==1&&d[3]==LLONG_MAX);",
"max-flow-matching": "A(maxFlow({{0,3,2,0},{0,0,1,2},{0,0,0,2},{0,0,0,0}},0,3)==4); A(maxMatching({{0,1},{0}},2)==2); A(maxMatching({{0},{0}},2)==1);",
"minimum-spanning-tree": "A(kruskal(4,{{1,0,1},{2,1,2},{3,0,2},{4,2,3}})==7);",
"topological-sort": "auto o=topologicalOrder(4,{{3,1},{1,0},{3,2},{2,0}}); A(o.size()==4&&o[0]==3&&o[3]==0); A(topologicalOrder(2,{{0,1},{1,0}}).size()<2);",
"union-find": "UnionFind u(4); A(u.unite(0,1)); A(!u.unite(1,0)); A(u.groups==3&&u.find(0)==u.find(1)&&u.find(2)!=u.find(0));",
"hash-counting": "A(pairWithSum({2,7,11,15},9)==make_pair(0,1)); A(countPairs({1,1,1},2)==3); A(groupWords({\"abc\",\"cab\",\"x\"}).size()==2);",
"modular-arithmetic": "A(power(2,10,1000)==24); long long x,y; A(extGcd(12,18,x,y)==6&&12*x+18*y==6); Binomials b(50); A(b.choose(5,2)==10&&b.choose(50,25)==126410606437752LL%MOD&&b.choose(3,5)==0);",
"dp-two-sequences": "A(commonSubsequence(\"GATTA\",\"TAGATA\")==4); A(editDistance(\"CART\",\"TRACE\")==4); A(editDistance(\"\",\"abc\")==3);",
"dp-bitmask": "A(assign({{4,1,3},{2,0,5},{3,2,2}})==5); A(shortestRoute({{0,1,9},{1,0,1},{9,1,0}})>0);",
"dp-interval": "A(mergeCost({4,1,3})==12||mergeCost({4,1,3})==13); A(mergeCost({5})==0); A(removalGain({3,1,5,8})==167);",
"dp-knapsack": "A(knapsackOnce({{1,1},{3,4},{4,5},{5,7}},7)==9); A(knapsackUnlimited({{3,4}},7)==8); auto r=reachableSums<20>({3,5}); A(r[8]&&!r[4]);",
"dp-linear": "A(bestApart({2,7,9,3,1},2)==12||bestApart({2,7,9,3,1},1)==12); A(countSteps(6,{1,2})==13);",
"greedy-exchange": "A(maxEvents({{1,4},{3,5},{0,6},{5,7},{8,9}}).size()==3); A(largestNumber({3,30,34,5,9})==\"9534330\"); A(largestNumber({0,0})==\"0\");",
"heap-top-k": "auto k=kLargest({5,1,9,7},2); sort(k.begin(),k.end()); A(k==V({7,9})); A(mergeSorted({{1,4},{},{2,3}})==V({1,2,3,4}));",
"merge-intervals": "auto m=mergeAll({{5,6},{1,3},{2,4}}); A(m.size()==2&&m[0][1]==4); A(mostAtOnce({{0,10},{5,15},{10,20}})==2);",
"sort-and-scan": "A(smallestGap({8,1,5})==3); A(matchAll({1,2,3},{1,1})==1); A(largestNumber({10,2})==\"210\");",
"sweep-line": "A(mostAtOnce({{0,10},{5,15},{12,20}})==2); A(mostAtOnce({})==0);",
"two-heaps": "RunningMedian r; r.add(5); A(r.median()==5); r.add(1); A(r.median()==3); r.add(9); A(r.median()==5);",
"coordinate-compression": "A(ranks({50,10,50,20})==V({2,0,2,1})); A(coveredLength({{0,5},{3,8},{10,11}})==9);",
"difference-array": "A(applyUpdates(4,{{0,2,5},{1,4,1}})==VL({5,6,1,1}));",
"fenwick-segment-tree": "Fenwick f(5); f.add(0,3); f.add(4,7); A(f.prefix(5)==10&&f.prefix(1)==3&&f.total(1,5)==7); SegmentTree t({5,2,7,1}); auto q=t.query(0,2); t.set(1,9); A((q==2&&t.query(0,2)==5)||(q==7&&t.query(0,2)==14)||(q==5&&t.query(0,2)==9));",
"prefix-sums": "auto t=build({1,2,3}); A(t[3]-t[1]==5); A(countWithSum({1,-1,1},1)==3); auto S=build2d({{1,2},{3,4}}); A(block(S,0,0,2,2)==10&&block(S,1,0,2,1)==3);",
"fast-slow-pointers": "vector<Node> n(5); for(int i=0;i<5;i++){n[i].val=i;n[i].next=i<4?&n[i+1]:nullptr;} A(middle(&n[0])->val==2); A(!loopStart(&n[0])); n[4].next=&n[2]; A(loopStart(&n[0])==&n[2]); A(loopLength([](long long x){return x*x%8;},3)==1);",
"monotonic-queue": "A(windowMax({1,3,-1,-3,5,3},3)==V({3,3,5,5}));",
"monotonic-stack": "auto [a,b]=nearestSmaller({2,1,3}); A(a[2]==1&&b[0]==1); A(largestRectangle({2,1,5,6,2,3})==10);",
"sliding-window": "A(longestWithKDistinct({1,2,1,3,4},2)==3); A(longestWithKDistinct({},2)==0); A(longestWithKDistinct({1},0)==0);",
"two-pointers": "A(pairInSorted({1,3,4,6},7)==make_pair(0,3)||pairInSorted({1,3,4,6},7)==make_pair(1,2)); V v={1,2,3,4}; keepInPlace(v,[](int x){return x%2==0;}); A(v==V({2,4})); V w={2,0,1,2,0}; threeWay(w,1); A(w==V({0,0,1,2,2}));",
"binary-search": "V a={1,3,3,5}; A(lowerBound(a,3)==1&&upperBound(a,3)==3&&lowerBound(a,9)==4&&findIndex(a,4)==-1&&findIndex(a,5)==3); A(firstTrue(0,10,[](int k){return k>=7;})==7);",
"binary-search-answer": "A(minCapacity({1,2,3,4,5,6,7,8,9,10},5)==15);",
"rolling-hash": "A(longestRepeat(\"banana\")==3); A(longestRepeat(\"abc\")==0);",
"string-matching": "A(failure(\"abab\")==V({0,0,1,2})); A(findAll(\"aaaa\",\"aa\")==V({0,1,2})); auto z=zFunction(\"aab\"); A(z[1]==1&&z[2]==0);",
"trie": "Trie t; t.insert(\"car\"); t.insert(\"cart\"); A(t.contains(\"car\")&&!t.contains(\"ca\")&&t.withPrefix(\"car\")==2&&t.withPrefix(\"x\")==0);",
"binary-lifting-lca": "Ancestors a({-1,0,0,1,1}); A(a.lca(3,4)==1&&a.lca(3,2)==0&&a.distance(3,2)==3&&a.kth(3,2)==0);",
"bst-operations": "TreeNode* r=nullptr; for(int x:{5,2,8,6}) r=insert(r,x); A(contains(r,6)&&!contains(r,7)); A(nextLarger(r,6)==8&&!nextLarger(r,8)); r=erase(r,5); A(!contains(r,5)&&contains(r,2)&&contains(r,8));",
"tree-traversal": "TreeNode b{1,nullptr,nullptr},c{3,nullptr,nullptr},a{2,&b,&c}; A(height(&a)==2&&height(nullptr)==0); A(inorder(&a)==V({1,2,3})); A(levels(&a)==vector<V>({{2},{1,3}}));",
"dp-tree": "A(bestIndependent({{1,2},{0},{0}},{3,2,2})==4); A(bestIndependent({{1},{0}},{9,2})==9);",
}
JAVA = {
"backtracking": "A(subsets(I(1,2,3)).size()==8);",
"bitmask-subsets": "long[] s=subsetSums(J(1,2,4)); A(s.length==8&&s[7]==7); A(submasks(5).equals(L(5,4,1,0)));",
"bellman-floyd": "long[] d=bellmanFord(3,new int[][]{{0,1,4},{0,2,5},{2,1,-3}},0); A(d[1]==2&&d[2]==5); long[][] w={{0,3,INF},{INF,0,1},{2,INF,0}}; floydWarshall(w); A(w[0][2]==4&&w[1][0]==3);",
"bfs": "A(E(distances(%s,0),0,1,2,-1)); A(E(distances(%s,0,2),0,1,0,-1));" % (JG4, JG4),
"dfs-components": "int[] c=componentLabels(%s); A(c[0]==c[1]&&c[1]==c[2]&&c[3]!=c[0]);" % JG4,
"dijkstra": "long[] d=dijkstra(L(L(I(1,4),I(2,1)),L(),L(I(1,2)),L()),0); A(d[1]==3&&d[2]==1&&d[3]==Long.MAX_VALUE);",
"max-flow-matching": "A(maxFlow(new int[][]{{0,3,2,0},{0,0,1,2},{0,0,0,2},{0,0,0,0}},0,3)==4); A(maxMatching(L(L(0,1),L(0)),2)==2); A(maxMatching(L(L(0),L(0)),2)==1);",
"minimum-spanning-tree": "A(kruskal(4,new int[][]{{1,0,1},{2,1,2},{3,0,2},{4,2,3}})==7);",
"topological-sort": "int[] o=topologicalOrder(4,new int[][]{{3,1},{1,0},{3,2},{2,0}}); A(o.length==4&&o[0]==3&&o[3]==0);",
"union-find": "UnionFind u=new UnionFind(4); A(u.union(0,1)); A(!u.union(1,0)); A(u.groups==3&&u.find(0)==u.find(1)&&u.find(2)!=u.find(0));",
"hash-counting": "A(E(pairWithSum(I(2,7,11,15),9),0,1)); A(countPairs(I(1,1,1),2)==3);",
"modular-arithmetic": "A(power(2,10,1000)==24); Binomials b=new Binomials(50); A(b.choose(5,2)==10&&b.choose(50,25)==126410606437752L%MOD&&b.choose(3,5)==0);",
"dp-two-sequences": "A(commonSubsequence(\"GATTA\",\"TAGATA\")==4); A(editDistance(\"CART\",\"TRACE\")==4);",
"dp-bitmask": "A(assign(new int[][]{{4,1,3},{2,0,5},{3,2,2}})==5);",
"dp-interval": "A(mergeCost(I(5))==0); A(removalGain(I(3,1,5,8))==167);",
"dp-knapsack": "A(knapsackOnce(I(1,3,4,5),I(1,4,5,7),7)==9); A(knapsackUnlimited(I(3),I(4),7)==8); A(canReach(I(3,5),8)&&!canReach(I(3,5),4));",
"dp-linear": "A(countSteps(6,I(1,2))==13);",
"greedy-exchange": "A(maxEvents(new int[][]{{1,4},{3,5},{0,6},{5,7},{8,9}}).size()==3); A(largestNumber(I(3,30,34,5,9)).equals(\"9534330\")); A(largestNumber(I(0,0)).equals(\"0\"));",
"heap-top-k": "List<Integer> k=new ArrayList<>(kLargest(I(5,1,9,7),2)); Collections.sort(k); A(k.equals(L(7,9))); A(mergeSorted(L(L(1,4),L(),L(2,3))).equals(L(1,2,3,4)));",
"merge-intervals": "int[][] m=merge(new int[][]{{5,6},{1,3},{2,4}}); A(m.length==2&&m[0][1]==4); A(mostAtOnce(new int[][]{{0,10},{5,15},{10,20}})==2);",
"sort-and-scan": "A(smallestGap(I(8,1,5))==3); A(match(I(1,2,3),I(1,1))==1); A(largestNumber(I(10,2)).equals(\"210\"));",
"sweep-line": "A(mostAtOnce(new int[][]{{0,10},{5,15},{12,20}})==2);",
"two-heaps": "RunningMedian r=new RunningMedian(); r.add(5); A(r.median()==5); r.add(1); A(r.median()==3); r.add(9); A(r.median()==5);",
"coordinate-compression": "A(E(ranks(I(50,10,50,20)),2,0,2,1)); A(coveredLength(new int[][]{{0,5},{3,8},{10,11}})==9);",
"difference-array": "A(Arrays.equals(applyUpdates(4,new int[][]{{0,2,5},{1,4,1}}),J(5,6,1,1)));",
"fenwick-segment-tree": "Fenwick f=new Fenwick(5); f.add(0,3); f.add(4,7); A(f.prefix(5)==10&&f.total(1,5)==7); SegmentTree t=new SegmentTree(I(5,2,7,1)); int q=t.query(0,2); t.set(1,9); A((q==2&&t.query(0,2)==5)||(q==7&&t.query(0,2)==14)||(q==5&&t.query(0,2)==9));",
"prefix-sums": "A(rangeSum(build(I(1,2,3)),1,3)==5); A(countWithSum(I(1,-1,1),1)==3); A(block(build2d(new int[][]{{1,2},{3,4}}),0,0,2,2)==10);",
"fast-slow-pointers": "Node e=new Node(4,null),d=new Node(3,e),c=new Node(2,d),b=new Node(1,c),a=new Node(0,b); A(middle(a).val==2); A(loopStart(a)==null); e.next=c; A(loopStart(a)==c); A(loopLength(x->x*x%8,3)==1);",
"monotonic-queue": "A(E(windowMax(I(1,3,-1,-3,5,3),3),3,3,5,5));",
"monotonic-stack": "int[][] n=nearestSmaller(I(2,1,3)); A(n[0][2]==1&&n[1][0]==1); A(largestRectangle(I(2,1,5,6,2,3))==10);",
"sliding-window": "A(longestWithKDistinct(I(1,2,1,3,4),2)==3); A(longestWithKDistinct(I(),2)==0);",
"two-pointers": "int[] v={1,2,3,4}; A(keepInPlace(v,x->x%2==0)==2&&v[0]==2&&v[1]==4); int[] w={2,0,1,2,0}; threeWay(w,1); A(E(w,0,0,1,2,2));",
"binary-search": "int[] a={1,3,3,5}; A(lowerBound(a,3)==1&&upperBound(a,3)==3&&find(a,4)==-1&&find(a,5)==3); A(firstTrue(0,10,k->k>=7)==7);",
"binary-search-answer": "A(minCapacity(I(1,2,3,4,5,6,7,8,9,10),5)==15);",
"rolling-hash": "A(longestRepeat(\"banana\")==3); A(longestRepeat(\"abc\")==0);",
"string-matching": "A(E(failure(\"abab\"),0,0,1,2)); A(findAll(\"aaaa\",\"aa\").equals(L(0,1,2)));",
"trie": "Trie t=new Trie(); t.insert(\"car\"); t.insert(\"cart\"); A(t.contains(\"car\")&&!t.contains(\"ca\")&&t.withPrefix(\"car\")==2);",
"binary-lifting-lca": "Ancestors a=new Ancestors(I(-1,0,0,1,1)); A(a.lca(3,4)==1&&a.lca(3,2)==0&&a.distance(3,2)==3&&a.kth(3,2)==0);",
"bst-operations": "TreeNode r=null; for(int x:I(5,2,8,6)) r=insert(r,x); A(contains(r,6)&&!contains(r,7)); A(nextLarger(r,6)==8&&nextLarger(r,8)==null); r=delete(r,5); A(!contains(r,5)&&contains(r,2)&&contains(r,8));",
"dp-tree": "A(bestIndependent(L(L(1,2),L(0),L(0)),J(3,2,2))==4);",
"tree-traversal": "TreeNode r=new TreeNode(2,new TreeNode(1,null,null),new TreeNode(3,null,null)); A(height(r)==2&&height(null)==0); A(inorder(r).equals(L(1,2,3))); A(levels(r).equals(L(L(2),L(1,3))));",
}
name = lambda i: "T_" + i.replace("-", "_")
with tempfile.TemporaryDirectory() as d:
    d = pathlib.Path(d)
    c = ["#include <bits/stdc++.h>", "using namespace std; using V=vector<int>; using VL=vector<long long>; int bad=0;", '#define A(...) do{ if(!(__VA_ARGS__)){bad++; printf("C++ FAIL %s: %s\\n",id,#__VA_ARGS__);} }while(0)']
    for i, t in CPP.items(): c += ["namespace %s {" % name(i), H[i]["cpp"], 'void test(){ const char* id="%s"; %s }}' % (i, t)]
    c += ["int main(){"] + ["%s::test();" % name(i) for i in CPP] + ['printf("C++: %d templates run, %%d failures\\n",bad); return bad; }' % len(CPP)]
    (d / "t.cpp").write_text("\n".join(c))
    r = subprocess.run(["g++", "-std=c++17", "-O0", "-fsanitize=undefined,address", "-o", str(d / "t"), str(d / "t.cpp")], capture_output=True, text=True)
    print(r.stderr[:1500]) if r.returncode else print(*(lambda x: (x.stdout, x.stderr[:800]))(subprocess.run([str(d / "t")], capture_output=True, text=True, timeout=30, env={**os.environ, "ASAN_OPTIONS": "detect_leaks=0"})), sep="")
    j = ["import java.util.*; import java.util.function.*;", 'class U { static int bad; static String id; static void A(boolean b){ if(!b){bad++; System.out.println("Java FAIL "+id);} } static int[] I(int... a){return a;} static long[] J(long... a){return a;} @SafeVarargs static <T> List<T> L(T... a){return Arrays.asList(a);} static boolean E(int[] a,int... b){return Arrays.equals(a,b);} }']
    for i, t in JAVA.items(): j += ["class %s extends U {" % name(i), H[i]["java"], 'static void test(){ id="%s"; %s } }' % (i, t)]
    j += ["class Main { public static void main(String[] a){"] + ["%s.test();" % name(i) for i in JAVA] + ['System.out.println("Java: %d templates run, "+U.bad+" failures"); } }' % len(JAVA)]
    (d / "Main.java").write_text("\n".join(j))
    r = subprocess.run(["javac", "-J-Xmx256m", "-nowarn", "-d", str(d), str(d / "Main.java")], capture_output=True, text=True)
    print(r.stderr[:2500]) if r.returncode else print(*(lambda x: (x.stdout, x.stderr[:800]))(subprocess.run(["java", "-Xmx128m", "-cp", str(d), "Main"], capture_output=True, text=True, timeout=30)), sep="")
print("not covered:", sorted(set(H) - set(CPP)), sorted(set(H) - set(JAVA)))
