import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import javax.swing.*;

class Product {
    String name, category, description = "", unit, date = "";
    double price;
    int stock;
    boolean active;
    BufferedImage image;
    String imageBase;
    Color color;

    Product(String name, String category, double price, String unit, int stock,
            boolean active, String imageBase, Color color) {
        this.name = name;
        this.category = category;
        this.price = price;
        this.unit = unit;
        this.stock = stock;
        this.active = active;
        this.imageBase = imageBase;
        this.color = color;
    }

    BufferedImage photo() {
        if (image != null) return image;
        return imageBase == null ? null : Ui.image(imageBase);
    }

    String shortPrice() { return "P " + Store.fmt(price) + "/" + unit; }

    String longPrice() { return "P" + String.format("%.2f", price) + " / " + unit; }
}
