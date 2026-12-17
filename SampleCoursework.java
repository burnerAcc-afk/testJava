import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Button;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Vector;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;


public class SampleCoursework {
  JScrollPane scrollPane;
    JTable table;
    String connectionUrl ="jdbc:sqlserver://localhost:1433;"
        +"DatabaseName=gamelibrary;encrypt=true;"
        +"trustServerCertificate=true; user=sa;password=setmefree";
        public JMenuBar createMenuBar(){
            JMenuBar menuBar;
            JMenu menu;
            JMenuItem menuItem;

            //
            menuBar = new JMenuBar();
            menu = new JMenu("File");
            menu.setMnemonic(KeyEvent.VK_F);

            menuItem = new JMenuItem("Exit",KeyEvent.VK_X);
            menuItem.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    System.exit(0);
                }
            } );
            menu.add(menuItem);
            menuBar.add(menu);
            menu = new JMenu("Data");
            menu.setMnemonic(KeyEvent.VK_D);
            menuItem = new JMenuItem("Create new", KeyEvent.VK_N);
            menuItem.addActionListener(new ActionListener(){
                 @Override
                public void actionPerformed(ActionEvent e){
                    createNew();
                }
            });
            menu.add(menuItem);
            menuItem = new JMenuItem("Delete row", KeyEvent.VK_D);
            menuItem.addActionListener(new ActionListener(){
                 @Override
                public void actionPerformed(ActionEvent e){
                    deleteRow();
                }
            });
            menu.add(menuItem);
            menuItem = new JMenuItem("Refresh table",KeyEvent.VK_R);
             menuItem.addActionListener(new ActionListener(){
                 @Override
                public void actionPerformed(ActionEvent e){
                    refreshTable();
                }
            });
            menu.add(menuItem);
            menuBar.add(menu);

            return menuBar;
        }

        public Container createContentPane(){
            JPanel contentPane = new JPanel(new BorderLayout());
            contentPane.setOpaque(true);


            table = new JTable(selectData());
            table.setPreferredScrollableViewportSize(new Dimension(500,100));
            table.setFillsViewportHeight(true);
            table.setAutoCreateRowSorter(true);
            scrollPane = new JScrollPane(table);

            contentPane.add(scrollPane, BorderLayout.CENTER);

            return contentPane;
        }
        private TableModel selectData(){
            try(
                Connection conn = DriverManager.getConnection(connectionUrl);
                Statement stm = conn.createStatement();){
                    String strSelect = "select * from games order by id";
                    ResultSet rset = stm.executeQuery(strSelect);

                    Vector<String> columnNames = new Vector<>();
                    columnNames.add("ID");
                    columnNames.add("Game Title");
                    columnNames.add("Game Publisher");
                    columnNames.add("Price");
                    columnNames.add("Verdict");

                    Vector<Vector<String>> data = new Vector<>();



                    while(rset.next()){
                        int id = rset.getInt("id");
                        String title = rset.getString("game_title");
                        String publisher = rset.getString("game_publisher");
                        double price = rset.getDouble("price");
                        int verdict = rset.getInt("verdict");

                        Vector<String>currentRow = new Vector<>();
                        currentRow.add(id+"");
                        currentRow.add(title);
                        currentRow.add(publisher);
                        currentRow.add(price+"");
                        currentRow.add(verdict+"");


                        data.add(currentRow);
                    }

                    return new DefaultTableModel(data, columnNames);
                } catch (SQLException ex){
                    JOptionPane.showMessageDialog(scrollPane, ex.toString());
            }

            return null;

        }

        private void refreshTable(){
            table.setModel(selectData());
        }

        private void createNew(){
            JFrame frame = new JFrame("Create new");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

            JPanel contentPane = new JPanel(new FlowLayout());
            contentPane.add(new JLabel("ID"));
            JTextField tfId = new JTextField(2);
            contentPane.add(tfId);

            contentPane.add(new JLabel("Title"));
            JTextField tfTitle = new JTextField(20);
            contentPane.add(tfTitle);

            contentPane.add(new JLabel("Publisher"));
            JTextField tfpublisher = new JTextField(20);
            contentPane.add(tfpublisher);

            contentPane.add(new JLabel("Price"));
            JTextField tfPrice = new JTextField(4);
            contentPane.add(tfPrice);

            contentPane.add(new JLabel("Verdict"));
            JTextField tfverdict = new JTextField(10);
            contentPane.add(tfverdict);

            Button bInsert = new Button("Вмъкни");
            bInsert.addActionListener(new ActionListener(){
                @Override
                public void actionPerformed(ActionEvent e){
                    try{
                        if (insertData(Integer.parseInt(tfId.getText()), tfTitle.getText(),tfpublisher.getText(),
                        Float.parseFloat(tfPrice.getText()), Integer.parseInt(tfverdict.getText()))){
                            frame.dispose();
                        }
                    }catch(Exception ex){
                        JOptionPane.showMessageDialog(scrollPane, ex.toString());
                    }
                }
            });
            contentPane.add(bInsert);
            frame.add(contentPane);

            frame.pack();

            frame.setVisible(true);
        }

        private void deleteRow(){
            try(
                Connection conn = DriverManager.getConnection(connectionUrl);){
                    String sqlInsert="delete from games where id=?";
                int row =table.getSelectedRow();
                int id = Integer.parseInt(table.getModel().getValueAt(row,0).toString());
                        PreparedStatement pstmt = conn.prepareStatement(sqlInsert);
                        pstmt.setInt(1,id);

                        pstmt.execute();
                        pstmt.close();

                }catch(SQLException ex){
                    JOptionPane.showMessageDialog(scrollPane, ex.toString());
                }
            }

        private boolean insertData(int id, String title, String publisher, float price, int verdict){
            try(
                Connection conn = DriverManager.getConnection(connectionUrl);){

                    String sqlInsert ="insert into games (id,title,publisher,price,verdict)"+"values (?, ?, ?, ?)";
                    PreparedStatement pstmt = conn.prepareStatement(sqlInsert);
                    pstmt.setInt(1,id);
                    pstmt.setString(2,title);
                    pstmt.setString(3, publisher);
                    pstmt.setFloat(4, price);
                    pstmt.setInt(5, verdict);

                    pstmt.execute();
                    pstmt.close();
                    return true;
            } catch(SQLException ex){
                JOptionPane.showMessageDialog(scrollPane, ex.toString());
            }
            return false;
        }

        private static void createAndShowGUI(){
            JFrame frame = new JFrame("Списък с игри, Георги Нешев, 24180009");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            SampleCoursework demo = new SampleCoursework();
            frame.setJMenuBar(demo.createMenuBar());
            frame.setContentPane(demo.createContentPane());

            frame.pack();
            frame.setVisible(true);
        }
        public static void main(String[] args){
            javax.swing.SwingUtilities.invokeLater(new Runnable(){
                public void run(){
                    createAndShowGUI();
                }
            });
        }
}

