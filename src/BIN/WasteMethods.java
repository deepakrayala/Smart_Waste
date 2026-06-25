package BIN;
import java.util.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
public class WasteMethods {

    Node root;
    Scanner sc = new Scanner(System.in);
    Connection con;
 // ========================= DATABASE =========================

    public void connectDB() {

        System.out.println("Entering connectDB()...");

        try {

            Class.forName("org.postgresql.Driver");

            System.out.println("Driver Loaded.");

            con = DriverManager.getConnection(
                    "jdbc:postgresql://localhost:5432/wastesense",
                    "postgres",
                    "POSTGRES"   // replace if your password is different
            );

            System.out.println("Database Connected Successfully.");

        } catch (Exception e) {

            System.out.println("Connection Failed!");
            e.printStackTrace();
        }
    }
    // BST

    public Node insert(Node root, int id, String loc, int fill) {

        if (root == null)
            return new Node(id, loc, fill);

        if (id < root.binId)
            root.left = insert(root.left, id, loc, fill);

        else if (id > root.binId)
            root.right = insert(root.right, id, loc, fill);

        else
            System.out.println("Bin ID already exists!");

        return root;
    }

    public void addWasteBin() {
System.out.println();
        System.out.println("Add Waste Bin ");

        System.out.print("Enter Bin ID : ");
        int id = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Location : ");
        String loc = sc.nextLine();

        System.out.print("Enter Fill Level (%) : ");
        int fill = sc.nextInt();

        root = insert(root, id, loc, fill);
        try {

            String sql = "INSERT INTO waste_bin (bin_id, location, fill_level) VALUES (?, ?, ?)";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, id);
            ps.setString(2, loc);
            ps.setInt(3, fill);

            int rows = ps.executeUpdate();

            System.out.println(rows + " row inserted into PostgreSQL.");

        } catch (SQLException e) {

            e.printStackTrace();
        }
        System.out.println("Waste Bin Added Successfully.");
    }

    public void inorder(Node root) {

        if (root != null) {

            inorder(root.left);

            System.out.printf("%-10d %-15s %d%%\n",
                    root.binId,
                    root.location,
                    root.fillLevel);

            inorder(root.right);
        }
    }

    public void displayBins() {

        if (root == null) {
System.out.println();
            System.out.println("No Waste Bin Records Found.");
            return;
        }
System.out.println();
        System.out.println("Waste Bin Report :");
        System.out.printf("%-10s %-15s %s\n",
                "Bin ID",
                "Location",
                "Fill Level");

        inorder(root);
    }
 // Priority

    public void addToPriority(Node root, PriorityQueue<Node> pq) {

        if (root == null)
            return;

        addToPriority(root.left, pq);

        pq.offer(root);

        addToPriority(root.right, pq);
    }

    public void displayPriorityCollection() {

        if (root == null) {
System.out.println();
            System.out.println("No Waste Bin Records Found.");
            return;
        }

        PriorityQueue<Node> pq = new PriorityQueue<>(
                (a, b) -> b.fillLevel - a.fillLevel
        );

        addToPriority(root, pq);
System.out.println();
        System.out.println("Priority Collection Order : ");

        System.out.printf("%-8s %-15s %-10s %-10s\n",
                "Bin ID",
                "Location",
                "Fill",
                "Priority");

        while (!pq.isEmpty()) {

            Node bin = pq.poll();

            String status;

            if (bin.fillLevel >= 90)
                status = "CRITICAL";
            else if (bin.fillLevel >= 70)
                status = "HIGH";
            else
                status = "NORMAL";

            System.out.printf("%-8d %-15s %-10d %-10s\n",
                    bin.binId,
                    bin.location,
                    bin.fillLevel,
                    status);
        }
    }
//Graph
    static class Edge {

        int dest;
        int weight;

        Edge(int d, int w) {

            dest = d;
            weight = w;
        }
    }

 //Dijktras

    public void dijkstra(List<List<Edge>> graph,
                         int source) {

        int V = graph.size();

        int dist[] = new int[V];

        Arrays.fill(dist, Integer.MAX_VALUE);

        dist[source] = 0;

        PriorityQueue<int[]> pq =
                new PriorityQueue<>(
                        Comparator.comparingInt(a -> a[1]));

        pq.add(new int[]{source, 0});
        boolean visited[] = new boolean[V];

        while (!pq.isEmpty()) {

            int current[] = pq.poll();

            int u = current[0];

            if (visited[u])
                continue;

            visited[u] = true;

            for (Edge e : graph.get(u)) {

                if (!visited[e.dest] &&
                        dist[u] != Integer.MAX_VALUE &&
                        dist[u] + e.weight < dist[e.dest]) {

                    dist[e.dest] = dist[u] + e.weight;

                    pq.add(new int[]{e.dest, dist[e.dest]});
                }
            }
        
        }
System.out.println();
        System.out.println("Shortest Route Report : ");

        System.out.printf("%-15s %-10s\n",
                "Destination",
                "Distance");

        for (int i = 0; i < V; i++) {

            System.out.printf("%-15d %-10d\n",
                    i,
                    dist[i]);
        
        }
    }
    // Weighted graph

    public List<List<Edge>> createWeightedGraph() {
System.out.println();
        System.out.print("Enter Number of Vertices : ");
        int V = sc.nextInt();

        List<List<Edge>> graph = new ArrayList<>();

        for (int i = 0; i < V; i++)
            graph.add(new ArrayList<>());

        System.out.print("Enter Number of Edges : ");
        int E = sc.nextInt();

        System.out.println("Enter Source Destination Weight");

        for (int i = 0; i < E; i++) {

            int u = sc.nextInt();
            int v = sc.nextInt();
            int w = sc.nextInt();

            if (u >= 0 && u < V && v >= 0 && v < V) {

                graph.get(u).add(new Edge(v, w));
                graph.get(v).add(new Edge(u, w));

            } else {

                System.out.println("Invalid Vertex Enter values between 0 and " + (V - 1));
                i--;
            }
        }

        return graph;
    }

    //Merge Sort

    public void mergeSort(int arr[], int l, int r) {

        if (l < r) {

            int m = (l + r) / 2;

            mergeSort(arr, l, m);
            mergeSort(arr, m + 1, r);

            merge(arr, l, m, r);
        }
    }

    public void merge(int arr[], int l, int m, int r) {

        int n1 = m - l + 1;
        int n2 = r - m;

        int L[] = new int[n1];
        int R[] = new int[n2];

        for (int i = 0; i < n1; i++)
            L[i] = arr[l + i];

        for (int j = 0; j < n2; j++)
            R[j] = arr[m + 1 + j];

        int i = 0, j = 0, k = l;

        while (i < n1 && j < n2) {

            if (L[i] <= R[j])
                arr[k++] = L[i++];
            else
                arr[k++] = R[j++];
        }

        while (i < n1)
            arr[k++] = L[i++];

        while (j < n2)
            arr[k++] = R[j++];
    }
    public void mergeSortNodes(ArrayList<Node> arr, int l, int r) {

        if (l < r) {

            int m = (l + r) / 2;

            mergeSortNodes(arr, l, m);
            mergeSortNodes(arr, m + 1, r);

            mergeNodes(arr, l, m, r);
        }
    }

    public void mergeNodes(ArrayList<Node> arr, int l, int m, int r) {

        int n1 = m - l + 1;
        int n2 = r - m;

        Node L[] = new Node[n1];
        Node R[] = new Node[n2];

        for (int i = 0; i < n1; i++)
            L[i] = arr.get(l + i);

        for (int j = 0; j < n2; j++)
            R[j] = arr.get(m + 1 + j);

        int i = 0, j = 0, k = l;

        while (i < n1 && j < n2) {

            if (L[i].fillLevel >= R[j].fillLevel)
                arr.set(k++, L[i++]);
            else
                arr.set(k++, R[j++]);
        }

        while (i < n1)
            arr.set(k++, L[i++]);

        while (j < n2)
            arr.set(k++, R[j++]);
    }
    ArrayList<Node> wasteBins = new ArrayList<>();

    public void collectBins(Node root) {

        if (root == null)
            return;

        collectBins(root.left);

        wasteBins.add(root);

        collectBins(root.right);
    }

    // LIS

    public int LIS(int arr[]) {

        int n = arr.length;

        int dp[] = new int[n];

        Arrays.fill(dp, 1);

        int max = 1;

        for (int i = 1; i < n; i++) {

            for (int j = 0; j < i; j++) {

                if (arr[i] > arr[j] && dp[i] < dp[j] + 1)
                    dp[i] = dp[j] + 1;
            }

            max = Math.max(max, dp[i]);
        }

        return max;
    }

    // Menu

    public void runProject() {
connectDB();
        while (true) {
System.out.println();
            System.out.println("Waste Sense");
            System.out.println("1. Add Waste Bin");
            System.out.println("2. Display Waste Bin Report");
            System.out.println("3. Show Priority Collection Order");
            System.out.println("4. Find Shortest Route (Dijkstra)");
            System.out.println("5. Generate Sorted Waste Report (Merge Sort)");
            System.out.println("6. Analyze Waste Trend (LIS)");
            System.out.println("7. Exit");

            System.out.print("Enter Choice : ");
            int choice = sc.nextInt();

            switch (choice) {

                case 1:
                    addWasteBin();
                    break;

                case 2:
                    displayBins();
                    break;

                case 3:

                    displayPriorityCollection();

                    break;

                case 4: {

                    List<List<Edge>> graph = createWeightedGraph();

                    System.out.print("Enter Source Vertex : ");
                    int source = sc.nextInt();

                    dijkstra(graph, source);

                    break;
                }

                case 5: {

                    if (root == null) {

                        System.out.println("No Waste Bin Records Found.");
                        break;
                    }

                    wasteBins.clear();

                    collectBins(root);

                    mergeSortNodes(wasteBins, 0, wasteBins.size() - 1);

                    System.out.println("Sorted Waste Report : ");

                    System.out.printf("%-10s %-15s %-10s\n",
                            "Bin ID",
                            "Location",
                            "Fill Level");

                    for (Node bin : wasteBins) {

                        System.out.printf("%-10d %-15s %d%%\n",
                                bin.binId,
                                bin.location,
                                bin.fillLevel);
                    }

                    break;
                }

                case 6: {

                    System.out.print("Enter Number of Days : ");
                    int n = sc.nextInt();

                    int trend[] = new int[n];

                    System.out.println("Enter Daily Waste Levels");

                    for(int i = 0; i < n; i++)
                        trend[i] = sc.nextInt();

                    System.out.println("Waste Growth Trend (LIS) = " + LIS(trend));

                    break;
                }

                case 7:

                    System.out.println("Thank You for Using WasteSense.");
                    return;

                default:

                    System.out.println("Invalid Choice.");
            }
        }
    }
}