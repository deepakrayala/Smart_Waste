package BIN;

public class Node {

    int binId;
    String location;
    int fillLevel;

    Node left;
    Node right;

    public Node(int binId, String location, int fillLevel) {
        this.binId = binId;
        this.location = location;
        this.fillLevel = fillLevel;
    }
}