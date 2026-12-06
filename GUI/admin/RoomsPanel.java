package GUI.admin;

import GUI.admin.preview.DemoData; // PREVIEW ONLY - remove before merging
import GUI.admin.preview.PreviewMode; // PREVIEW ONLY - remove before merging
import models.Room;
import services.AdminManagementService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.List;

public class RoomsPanel extends JPanel {

    private final AdminManagementService service = new AdminManagementService();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Room ID", "Room Name", "Capacity"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    private final JTextField roomIdField = new JTextField(18);
    private final JTextField roomNameField = new JTextField(18);
    private final JTextField capacityField = new JTextField(18);

    private final JButton addButton = new JButton("Add");
    private final JButton updateButton = new JButton("Update");
    private final JButton deleteButton = new JButton("Delete");
    private final JButton clearButton = new JButton("Clear");
    private final JButton refreshButton = new JButton("Refresh");

    public RoomsPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buildTopPanel(), BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(buildFormPanel(), BorderLayout.SOUTH);

        wireEvents();
        loadRooms();
    }

    private JPanel buildTopPanel() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.add(new JLabel("Manage rooms. Select a row to edit or delete."));
        top.add(refreshButton);
        return top;
    }

    private JScrollPane buildTablePanel() {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        return new JScrollPane(table);
    }

    private JPanel buildFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Room Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        addField(form, gbc, row++, "Room ID:", roomIdField);
        addField(form, gbc, row++, "Room Name:", roomNameField);
        addField(form, gbc, row++, "Capacity (positive integer):", capacityField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        form.add(buttons, gbc);
        return form;
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row, String label, JTextField field) {
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private void wireEvents() {
        refreshButton.addActionListener(e -> loadRooms());
        clearButton.addActionListener(e -> clearForm());
        addButton.addActionListener(e -> addRoom());
        updateButton.addActionListener(e -> updateRoom());
        deleteButton.addActionListener(e -> deleteRoom());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedRowIntoForm();
            }
        });
    }

    private void loadRooms() {
        setBusy(true);
        SwingWorker<List<Room>, Void> worker = new SwingWorker<List<Room>, Void>() {
            @Override
            protected List<Room> doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { return DemoData.listRooms(); } // PREVIEW ONLY - remove before merging
                return service.listRooms();
            }

            @Override
            protected void done() {
                try {
                    setTableRows(get());
                } catch (Exception ex) {
                    showError("Failed to load rooms.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private void addRoom() {
        Room room;
        try {
            room = readForm();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (roomIdExists(room.getRoomId())) {
            JOptionPane.showMessageDialog(this, "A room with this Room ID already exists.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setBusy(true);
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { DemoData.addRoom(room); return null; } // PREVIEW ONLY - remove before merging
                service.addRoom(room);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(RoomsPanel.this, "Room added successfully.");
                    clearForm();
                    loadRooms();
                } catch (Exception ex) {
                    showError("Failed to add room.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private void updateRoom() {
        Room room;
        try {
            room = readForm();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!roomIdExists(room.getRoomId())) {
            JOptionPane.showMessageDialog(this, "Select an existing room to update.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setBusy(true);
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { DemoData.updateRoom(room); return null; } // PREVIEW ONLY - remove before merging
                service.updateRoom(room);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(RoomsPanel.this, "Room updated successfully.");
                    clearForm();
                    loadRooms();
                } catch (Exception ex) {
                    showError("Failed to update room.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private void deleteRoom() {
        String roomId = roomIdField.getText().trim();
        if (roomId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a room to delete.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete room '" + roomId + "'? This is only allowed if no room allocations exist.",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        setBusy(true);
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (PreviewMode.isEnabled()) { DemoData.deleteRoom(roomId); return null; } // PREVIEW ONLY - remove before merging
                service.deleteRoom(roomId);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(RoomsPanel.this, "Room deleted successfully.");
                    clearForm();
                    loadRooms();
                } catch (Exception ex) {
                    showError("Failed to delete room.", ex);
                } finally {
                    setBusy(false);
                }
            }
        };
        worker.execute();
    }

    private Room readForm() {
        String roomId = requireField(roomIdField.getText(), "Room ID");
        String roomName = requireField(roomNameField.getText(), "Room Name");
        String capacityText = requireField(capacityField.getText(), "Capacity");

        int capacity;
        try {
            capacity = Integer.parseInt(capacityText);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Capacity must be a positive integer.");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be a positive integer.");
        }

        return new Room(roomId, roomName, capacity);
    }

    private void loadSelectedRowIntoForm() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        roomIdField.setText(valueAt(row, 0));
        roomNameField.setText(valueAt(row, 1));
        capacityField.setText(valueAt(row, 2));
        roomIdField.setEnabled(false);
    }

    private void clearForm() {
        roomIdField.setText("");
        roomNameField.setText("");
        capacityField.setText("");
        roomIdField.setEnabled(true);
        table.clearSelection();
    }

    private void setTableRows(List<Room> rooms) {
        tableModel.setRowCount(0);
        for (Room r : rooms) {
            tableModel.addRow(new Object[]{
                    r.getRoomId(),
                    r.getRoomName(),
                    r.getCapacity()
            });
        }
    }

    private boolean roomIdExists(String roomId) {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String existing = String.valueOf(tableModel.getValueAt(i, 0));
            if (existing.equalsIgnoreCase(roomId)) {
                return true;
            }
        }
        return false;
    }

    private String valueAt(int row, int col) {
        Object v = tableModel.getValueAt(row, col);
        return v == null ? "" : v.toString();
    }

    private String requireField(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        return value.trim();
    }

    private void setBusy(boolean busy) {
        addButton.setEnabled(!busy);
        updateButton.setEnabled(!busy);
        deleteButton.setEnabled(!busy);
        clearButton.setEnabled(!busy);
        refreshButton.setEnabled(!busy);
        table.setEnabled(!busy);
    }

    private void showError(String friendlyMessage, Exception ex) {
        Throwable cause = ex;
        if (ex instanceof java.util.concurrent.ExecutionException && ex.getCause() != null) {
            cause = ex.getCause();
        }
        if (cause instanceof IllegalArgumentException) {
            JOptionPane.showMessageDialog(this, cause.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (cause instanceof SQLException) {
            SQLException sqlEx = (SQLException) cause;
            JOptionPane.showMessageDialog(this, friendlyMessage + "\n" + friendlySqlMessage(sqlEx),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(this,
                friendlyMessage + "\n" + (cause.getMessage() == null ? "Unexpected error." : cause.getMessage()),
                "Error", JOptionPane.ERROR_MESSAGE);
    }

    private String friendlySqlMessage(SQLException ex) {
        String msg = ex.getMessage() == null ? "" : ex.getMessage().toLowerCase();
        if (msg.contains("duplicate") || msg.contains("unique")) {
            return "A room with the same Room ID already exists.";
        }
        if (msg.contains("foreign key") || msg.contains("cannot add or update a child row")) {
            return "The operation failed because a related record is missing (foreign key constraint).";
        }
        if (msg.contains("cannot delete or update a parent row")) {
            return "Cannot delete this room because related records exist (for example room allocations).";
        }
        return "Please check the data and try again. (" + ex.getMessage() + ")";
    }
}
