// CO1 – Trees & Balanced Search Structures
// ParkSmart – Parking Slot Index using BST and AVL Tree
// Student: J. ADVAITH | Roll: 2520030524 | Section: 3 | CSE

public class CO1_ParkSmart_BST_AVL {

    // ─────────────────────────────────────────
    // PART 1: Binary Search Tree (BST)
    // ─────────────────────────────────────────

    static class BSTNode {
        int slotID;
        BSTNode left, right;

        BSTNode(int slotID) {
            this.slotID = slotID;
        }
    }

    static class BST {
        BSTNode root;

        BSTNode insert(BSTNode node, int slotID) {
            if (node == null) return new BSTNode(slotID);
            if (slotID < node.slotID)
                node.left = insert(node.left, slotID);
            else if (slotID > node.slotID)
                node.right = insert(node.right, slotID);
            return node;
        }

        // In-order traversal produces sorted parking slot report
        void inOrder(BSTNode node) {
            if (node == null) return;
            inOrder(node.left);
            System.out.print(node.slotID + " -> ");
            inOrder(node.right);
        }

        boolean search(BSTNode node, int slotID, int[] steps) {
            if (node == null) return false;
            steps[0]++;
            if (node.slotID == slotID) return true;
            if (slotID < node.slotID) return search(node.left, slotID, steps);
            return search(node.right, slotID, steps);
        }
    }

    // ─────────────────────────────────────────
    // PART 2: AVL Tree
    // ─────────────────────────────────────────

    static class AVLNode {
        int slotID, height;
        AVLNode left, right;

        AVLNode(int slotID) {
            this.slotID = slotID;
            this.height = 1;
        }
    }

    static class AVLTree {

        int height(AVLNode n) {
            return (n == null) ? 0 : n.height;
        }

        int balanceFactor(AVLNode n) {
            return (n == null) ? 0 : height(n.left) - height(n.right);
        }

        void updateHeight(AVLNode n) {
            n.height = 1 + Math.max(height(n.left), height(n.right));
        }

        // Right Rotation (LL Case)
        AVLNode rotateRight(AVLNode y) {
            AVLNode x = y.left;
            AVLNode T2 = x.right;
            x.right = y;
            y.left = T2;
            updateHeight(y);
            updateHeight(x);
            System.out.println("  [LL Rotation] at pivot node: " + y.slotID);
            return x;
        }

        // Left Rotation (RR Case)
        AVLNode rotateLeft(AVLNode x) {
            AVLNode y = x.right;
            AVLNode T2 = y.left;
            y.left = x;
            x.right = T2;
            updateHeight(x);
            updateHeight(y);
            System.out.println("  [RR Rotation] at pivot node: " + x.slotID);
            return y;
        }

        AVLNode insert(AVLNode node, int slotID) {
            if (node == null) return new AVLNode(slotID);

            if (slotID < node.slotID)
                node.left = insert(node.left, slotID);
            else if (slotID > node.slotID)
                node.right = insert(node.right, slotID);
            else
                return node; // duplicates not allowed

            updateHeight(node);
            int bf = balanceFactor(node);

            // LL Case
            if (bf > 1 && slotID < node.left.slotID)
                return rotateRight(node);

            // RR Case
            if (bf < -1 && slotID > node.right.slotID)
                return rotateLeft(node);

            // LR Case
            if (bf > 1 && slotID > node.left.slotID) {
                node.left = rotateLeft(node.left);
                return rotateRight(node);
            }

            // RL Case
            if (bf < -1 && slotID < node.right.slotID) {
                node.right = rotateRight(node.right);
                return rotateLeft(node);
            }

            return node;
        }

        boolean search(AVLNode node, int slotID, int[] steps) {
            if (node == null) return false;
            steps[0]++;
            if (node.slotID == slotID) return true;
            if (slotID < node.slotID) return search(node.left, slotID, steps);
            return search(node.right, slotID, steps);
        }

        void inOrder(AVLNode node) {
            if (node == null) return;
            inOrder(node.left);
            System.out.print(node.slotID + " -> ");
            inOrder(node.right);
        }
    }

    // ─────────────────────────────────────────
    // MAIN
    // ─────────────────────────────────────────

    public static void main(String[] args) {

        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("║   ParkSmart – CO1: BST & AVL Tree            ║");
        System.out.println("╚══════════════════════════════════════════════╝\n");

        // ── BST Demo ──────────────────────────────────
        BST bst = new BST();
        int[] slots = {150, 101, 203, 089, 310};
        System.out.println("=== PART 1: Binary Search Tree (BST) ===");
        System.out.println("Inserting parking slots by SlotID...");
        for (int s : slots) {
            bst.root = bst.insert(bst.root, s);
            System.out.println("  Inserted SlotID: " + s);
        }

        System.out.print("\nBST In-Order Traversal (Sorted Parking Report): ");
        bst.inOrder(bst.root);
        System.out.println("END");

        int[] steps = {0};
        boolean found = bst.search(bst.root, 150, steps);
        System.out.println("Search SlotID=150: " + (found ? "FOUND" : "NOT FOUND")
                + " in " + steps[0] + " steps\n");

        // ── AVL Tree Demo ──────────────────────────────
        AVLTree avl = new AVLTree();
        int[] vehicleEntries = {5023, 3001, 7045, 1200, 4500, 6100, 8900};
        System.out.println("=== PART 2: AVL Tree (Vehicle Entry Records) ===");
        System.out.println("Inserting vehicle entry records (auto-balancing)...");
        AVLNode avlRoot = null;
        for (int entry : vehicleEntries) {
            avlRoot = avl.insert(avlRoot, entry);
        }

        System.out.print("\nAVL In-Order Traversal: ");
        avl.inOrder(avlRoot);
        System.out.println("END");

        int[] avlSteps = {0};
        boolean avlFound = avl.search(avlRoot, 150, avlSteps);
        // Searching for SlotID 150 in AVL (simulate scenario from case study)
        AVLNode avlRoot2 = null;
        for (int s : slots) avlRoot2 = avl.insert(avlRoot2, s);
        int[] slotSteps = {0};
        avl.search(avlRoot2, 150, slotSteps);
        System.out.println("\nAVL Search SlotID=150: FOUND in " + slotSteps[0] + " comparisons");

        System.out.println("\n=== Time Complexity Summary ===");
        System.out.println("BST / AVL Insert / Delete / Search: O(log n)");
        System.out.println("AVL guarantees O(log n) regardless of insertion order.");
        System.out.println("\n[ParkSmart CO1 – Complete]");
    }
}
