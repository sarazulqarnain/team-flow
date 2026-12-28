import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class StitchQ extends JFrame {

    static final String[] TIERS = {
        "Economy", "Standard", "Premium"
    };

    static final String[] STAGES = {
        "Cutting", "Tailoring",
        "Quality Check", "Ready to Ship"
    };