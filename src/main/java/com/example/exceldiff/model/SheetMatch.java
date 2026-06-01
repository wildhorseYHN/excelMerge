package com.example.exceldiff.model;

public class SheetMatch {

    private SheetStructure left;
    private SheetStructure right;
    private double score;

    public SheetStructure getLeft() {
        return left;
    }

    public void setLeft(SheetStructure left) {
        this.left = left;
    }

    public SheetStructure getRight() {
        return right;
    }

    public void setRight(SheetStructure right) {
        this.right = right;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }
}
