import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Random;

public class BinomialHeap {
    private Node head;
    private Node minNode;
    public long ops = 0;

    public BinomialHeap() {
        this.head = null;
        this.minNode = null;
    }
    //объединяет два списка корневых узлов
    private Node merge(Node h1, Node h2) {
        if (h1 == null) return h2;
        if (h2 == null) return h1;
        Node newHead = null, tail = null;
        while (h1 != null && h2 != null) {
            ops++;
            Node temp;
            if (h1.getDegree() <= h2.getDegree()) {
                temp = h1;
                h1 = h1.getSibling();
            } else {
                temp = h2;
                h2 = h2.getSibling();
            }
            if (newHead == null) {
                newHead = tail = temp;
            } else {
                tail.setSibling(temp);
                tail = temp;
            }
        }
        if (h1 != null) tail.setSibling(h1);
        else if (h2 != null) tail.setSibling(h2);
        return newHead;
    }
    //слияние двух деревьев(добавление ребенка)
    private void link(Node child, Node parent) {
        ops += 4;
        child.setParent(parent);
        child.setSibling(parent.getChild());
        parent.setChild(child);
        parent.setDegree(parent.getDegree() + 1);
    }
    //слияние двух куч
    public void union(BinomialHeap other) {
        if (other == null || other.head == null) return;
        this.head = merge(this.head, other.head);
        other.head = null;
        if (this.head == null) return;

        Node prev = null, curr = this.head, next = curr.getSibling();
        while (next != null) {
            ops++;
            if (curr.getDegree() != next.getDegree() ||
                    (next.getSibling() != null && next.getDegree() == next.getSibling().getDegree())) {
                prev = curr;
                curr = next;
            } else {
                ops++;
                if (curr.getKey() <= next.getKey()) {
                    curr.setSibling(next.getSibling());
                    link(next, curr);
                } else {
                    if (prev == null) this.head = next;
                    else prev.setSibling(next);
                    link(curr, next);
                    curr = next;
                }
            }
            next = curr.getSibling();
        }
        updateMinNode();
    }
    //вставка
    public void insert(int key) {
        ops = 0;
        BinomialHeap temp = new BinomialHeap();
        temp.head = new Node(key);
        temp.minNode = temp.head;
        this.union(temp);
    }

    //проверяет существует ли узел
    public boolean search(int key) {
        ops = 0;
        return findNode(head, key) != null;
    }

    //ищет узел
    private Node findNode(Node root, int key) {
        while (root != null) {
            ops++;
            if (root.getKey() == key) return root;
            Node found = findNode(root.getChild(), key);
            if (found != null) return found;
            root = root.getSibling();
        }
        return null;
    }
    //удаление
    public boolean delete(int key) {
        ops = 0;
        Node target = findNode(head, key);
        if (target == null) return false;

        if (target.getParent() == null) {
            head = removeFromRoots(head, target);
        } else {
            Node parent = target.getParent();
            if (parent.getChild() == target) {
                parent.setChild(target.getSibling());
            } else {
                Node curr = parent.getChild();
                while (curr.getSibling() != target) {
                    ops++;
                    curr = curr.getSibling();
                }
                curr.setSibling(target.getSibling());
            }
            parent.setDegree(parent.getDegree() - 1);
            target.setParent(null);
        }

        if (target.getChild() != null) {
            Node childHead = reverseList(target.getChild());
            BinomialHeap childHeap = new BinomialHeap();
            childHeap.head = childHead;
            this.union(childHeap);
        }
        target.setSibling(null);
        updateMinNode();
        return true;
    }
    //удаление узла из списка корневых узлов (используем когда узел является корневым)
    private Node removeFromRoots(Node h, Node target) {
        if (h == target) return h.getSibling();
        Node curr = h;
        while (curr != null && curr.getSibling() != target) {
            ops++;
            curr = curr.getSibling();
        }
        if (curr != null) curr.setSibling(target.getSibling());
        return h;
    }
    //разворачивает список узлов
    private Node reverseList(Node node) {
        Node prev = null, curr = node;
        while (curr != null) {
            Node next = curr.getSibling();
            curr.setSibling(prev);
            prev = curr;
            curr = next;
        }
        return prev;
    }

    private void updateMinNode() {
        if (head == null) {
            minNode = null;
            return;
        }
        Node curr = head;
        minNode = head;
        while (curr != null) {
            ops++;
            if (curr.getKey() < minNode.getKey()) minNode = curr;
            curr = curr.getSibling();
        }
    }

}


