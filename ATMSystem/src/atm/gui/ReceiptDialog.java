package atm.gui;

import atm.model.Receipt;
import atm.model.Transaction;
import java.awt.*;
import javax.swing.*;

public class ReceiptDialog extends JDialog {
    public ReceiptDialog(Window owner, Transaction t, String customerName) {
        super(owner, "Receipt", ModalityType.APPLICATION_MODAL);
        Receipt r = new Receipt(t);
        r.setCustomerName(customerName);
        JTextArea area = new JTextArea(r.generateText());
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 14));
        area.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JButton save = Ui.button("Save to file");
        save.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setSelectedFile(new java.io.File("receipt_" + t.getTransactionId() + ".txt"));
            if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                if (r.saveToFile(fc.getSelectedFile().getPath())) Ui.info(this, "Receipt saved.");
                else Ui.error(this, "Could not save receipt.");
            }
        });
        JButton close = Ui.button("Close");
        close.addActionListener(e -> dispose());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(save); south.add(close);
        add(area, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(owner);
    }
}
