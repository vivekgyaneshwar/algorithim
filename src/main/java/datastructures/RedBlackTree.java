package datastructures;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

/** A red-black search tree containing unique, naturally ordered values. */
public class RedBlackTree<T extends Comparable<? super T>> {
	private final Node<T> nil = new Node<>(null, false);
	private Node<T> root = nil;
	private int size;

	private static final class Node<E> {
		E value;
		boolean red;
		Node<E> left;
		Node<E> right;
		Node<E> parent;

		Node(E value, boolean red) {
			this.value = value;
			this.red = red;
		}
	}

	public RedBlackTree() {
		nil.left = nil;
		nil.right = nil;
		nil.parent = nil;
	}

	/** Adds a value, returning false if it is already present. */
	public boolean insert(T value) {
		Objects.requireNonNull(value, "value");
		Node<T> parent = nil;
		Node<T> current = root;
		while (current != nil) {
			parent = current;
			int comparison = value.compareTo(current.value);
			if (comparison == 0) return false;
			current = comparison < 0 ? current.left : current.right;
		}

		Node<T> node = new Node<>(value, true);
		node.left = nil;
		node.right = nil;
		node.parent = parent;
		if (parent == nil) root = node;
		else if (value.compareTo(parent.value) < 0) parent.left = node;
		else parent.right = node;
		size++;
		fixAfterInsert(node);
		return true;
	}

	/** Removes a value, returning false if it is not present. */
	public boolean delete(T value) {
		Objects.requireNonNull(value, "value");
		Node<T> node = findNode(value);
		if (node == nil) return false;

		Node<T> moved = node;
		boolean movedWasRed = moved.red;
		Node<T> replacement;
		if (node.left == nil) {
			replacement = node.right;
			transplant(node, node.right);
		} else if (node.right == nil) {
			replacement = node.left;
			transplant(node, node.left);
		} else {
			moved = minimumNode(node.right);
			movedWasRed = moved.red;
			replacement = moved.right;
			if (moved.parent == node) {
				replacement.parent = moved;
			} else {
				transplant(moved, moved.right);
				moved.right = node.right;
				moved.right.parent = moved;
			}
			transplant(node, moved);
			moved.left = node.left;
			moved.left.parent = moved;
			moved.red = node.red;
		}
		size--;
		if (!movedWasRed) fixAfterDelete(replacement);
		return true;
	}

	public boolean contains(T value) {
		Objects.requireNonNull(value, "value");
		return findNode(value) != nil;
	}

	/** Alias for {@link #contains(Comparable)}. */
	public boolean search(T value) {
		return contains(value);
	}

	public int size() {
		return size;
	}

	public boolean isEmpty() {
		return size == 0;
	}

	public void clear() {
		root = nil;
		nil.parent = nil;
		size = 0;
	}

	public T minimum() {
		if (root == nil) throw new NoSuchElementException("Tree is empty");
		return minimumNode(root).value;
	}

	public T maximum() {
		if (root == nil) throw new NoSuchElementException("Tree is empty");
		Node<T> node = root;
		while (node.right != nil) node = node.right;
		return node.value;
	}

	/** Returns the values in ascending order. */
	public List<T> inOrderTraversal() {
		List<T> values = new ArrayList<>(size);
		appendInOrder(root, values);
		return values;
	}

	/** Checks the ordering and red-black balancing invariants. */
	public boolean isValidRedBlackTree() {
		if (nil.red || nil.left != nil || nil.right != nil) return false;
		if (root == nil) return size == 0;
		if (root.parent != nil || root.red) return false;
		int[] count = {0};
		return validate(root, null, null, count) >= 0 && count[0] == size;
	}

	private Node<T> findNode(T value) {
		Node<T> node = root;
		while (node != nil) {
			int comparison = value.compareTo(node.value);
			if (comparison == 0) return node;
			node = comparison < 0 ? node.left : node.right;
		}
		return nil;
	}

	private Node<T> minimumNode(Node<T> node) {
		while (node.left != nil) node = node.left;
		return node;
	}

	private void appendInOrder(Node<T> node, List<T> values) {
		if (node == nil) return;
		appendInOrder(node.left, values);
		values.add(node.value);
		appendInOrder(node.right, values);
	}

	private int validate(Node<T> node, T lower, T upper, int[] count) {
		if (node == nil) return 1;
		if ((lower != null && node.value.compareTo(lower) <= 0)
				|| (upper != null && node.value.compareTo(upper) >= 0)
				|| node.left == null || node.right == null || node.parent == null
				|| (node.left != nil && node.left.parent != node)
				|| (node.right != nil && node.right.parent != node)
				|| (node.red && (node.left.red || node.right.red))) return -1;
		count[0]++;
		int leftHeight = validate(node.left, lower, node.value, count);
		int rightHeight = validate(node.right, node.value, upper, count);
		if (leftHeight < 0 || leftHeight != rightHeight) return -1;
		return leftHeight + (node.red ? 0 : 1);
	}

	private void rotateLeft(Node<T> node) {
		Node<T> pivot = node.right;
		node.right = pivot.left;
		if (pivot.left != nil) pivot.left.parent = node;
		pivot.parent = node.parent;
		if (node.parent == nil) root = pivot;
		else if (node == node.parent.left) node.parent.left = pivot;
		else node.parent.right = pivot;
		pivot.left = node;
		node.parent = pivot;
	}

	private void rotateRight(Node<T> node) {
		Node<T> pivot = node.left;
		node.left = pivot.right;
		if (pivot.right != nil) pivot.right.parent = node;
		pivot.parent = node.parent;
		if (node.parent == nil) root = pivot;
		else if (node == node.parent.right) node.parent.right = pivot;
		else node.parent.left = pivot;
		pivot.right = node;
		node.parent = pivot;
	}

	private void fixAfterInsert(Node<T> node) {
		while (node.parent.red) {
			if (node.parent == node.parent.parent.left) {
				Node<T> uncle = node.parent.parent.right;
				if (uncle.red) {
					node.parent.red = false;
					uncle.red = false;
					node.parent.parent.red = true;
					node = node.parent.parent;
				} else {
					if (node == node.parent.right) {
						node = node.parent;
						rotateLeft(node);
					}
					node.parent.red = false;
					node.parent.parent.red = true;
					rotateRight(node.parent.parent);
				}
			} else {
				Node<T> uncle = node.parent.parent.left;
				if (uncle.red) {
					node.parent.red = false;
					uncle.red = false;
					node.parent.parent.red = true;
					node = node.parent.parent;
				} else {
					if (node == node.parent.left) {
						node = node.parent;
						rotateRight(node);
					}
					node.parent.red = false;
					node.parent.parent.red = true;
					rotateLeft(node.parent.parent);
				}
			}
		}
		root.red = false;
	}

	private void transplant(Node<T> oldNode, Node<T> newNode) {
		if (oldNode.parent == nil) root = newNode;
		else if (oldNode == oldNode.parent.left) oldNode.parent.left = newNode;
		else oldNode.parent.right = newNode;
		newNode.parent = oldNode.parent;
	}

	private void fixAfterDelete(Node<T> node) {
		while (node != root && !node.red) {
			if (node == node.parent.left) {
				Node<T> sibling = node.parent.right;
				if (sibling.red) {
					sibling.red = false;
					node.parent.red = true;
					rotateLeft(node.parent);
					sibling = node.parent.right;
				}
				if (!sibling.left.red && !sibling.right.red) {
					sibling.red = true;
					node = node.parent;
				} else {
					if (!sibling.right.red) {
						sibling.left.red = false;
						sibling.red = true;
						rotateRight(sibling);
						sibling = node.parent.right;
					}
					sibling.red = node.parent.red;
					node.parent.red = false;
					sibling.right.red = false;
					rotateLeft(node.parent);
					node = root;
				}
			} else {
				Node<T> sibling = node.parent.left;
				if (sibling.red) {
					sibling.red = false;
					node.parent.red = true;
					rotateRight(node.parent);
					sibling = node.parent.left;
				}
				if (!sibling.right.red && !sibling.left.red) {
					sibling.red = true;
					node = node.parent;
				} else {
					if (!sibling.left.red) {
						sibling.right.red = false;
						sibling.red = true;
						rotateLeft(sibling);
						sibling = node.parent.left;
					}
					sibling.red = node.parent.red;
					node.parent.red = false;
					sibling.left.red = false;
					rotateRight(node.parent);
					node = root;
				}
			}
		}
		node.red = false;
	}
}
