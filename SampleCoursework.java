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
    String connectionUrl ="jdbc:sqlserver://localhost:1433;" + "DatabaseName=gamelibrary;encrypt=true;" +
"trustServerCertificate=true;user=sa;password=setmefree";
        public JMenuBar createMenuBar(){
            JMenuBar menuBar;
            JMenu menu;
            JMenuItem menuItem;

            //Създаване на меню бар
            menuBar = new JMenuBar();
            //създаване на първото меню
            menu = new JMenu("File");
            menu.setMnemonic(KeyEvent.VK_F);
            //подменю Exit, което затваря програмата
            menuItem = new JMenuItem("Exit",KeyEvent.VK_X);
            menuItem.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    System.exit(0);
                }
            } );
            menu.add(menuItem);
            menuBar.add(menu);
            //Създаване на второто меню
            menu = new JMenu("Data");
            menu.setMnemonic(KeyEvent.VK_D);
            //първо подменю Create new, с което се вика метода createNew()
            menuItem = new JMenuItem("Create new", KeyEvent.VK_N);
            menuItem.addActionListener(new ActionListener(){
                @Override
                public void actionPerformed(ActionEvent e){
                    createNew();
                }
            });
            menu.add(menuItem);
            //второ подменю Delete row, с което се вика метода deleteRow()
            menuItem = new JMenuItem("Delete row", KeyEvent.VK_D);
            menuItem.addActionListener(new ActionListener(){
                 @Override
                public void actionPerformed(ActionEvent e){
                    deleteRow();
                }
            });
            menu.add(menuItem);
            //трето подменю Refresh table, с което се вика метода refreshTable()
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
            //създаване на панел със съдържание
            JPanel contentPane = new JPanel(new BorderLayout());
            contentPane.setOpaque(true);
            //създаване на таблица
            table = new JTable(selectData());
            table.setPreferredScrollableViewportSize(new Dimension(500,100));
            table.setFillsViewportHeight(true);
            table.setAutoCreateRowSorter(true);
            scrollPane = new JScrollPane(table);

            //добавяне на таблицата към панела със съдържание
            contentPane.add(scrollPane, BorderLayout.CENTER);

            return contentPane;
        }
        //Обновяване на таблицата
        private TableModel selectData(){
            try(//връзка с базата данни
                Connection conn = DriverManager.getConnection(connectionUrl);
                //statement za conn
                Statement stm = conn.createStatement();){
                    //statementa изпълнява заявката в базата данни
                    String strSelect = "select * from games order by id";
                    //резултатът от заявката се връща в Resultset rset
                    ResultSet rset = stm.executeQuery(strSelect);
                    //Колекция с имената на колоните
                    Vector<String> columnNames = new Vector<>();
                    columnNames.add("ID");
                    columnNames.add("Game Title");
                    columnNames.add("Game Publisher");
                    columnNames.add("Price");
                    columnNames.add("Verdict");

                    Vector<Vector<String>> data = new Vector<>();
                    //прелистване на заявката чрез .next(), като за всеки ред се извлича съответния тип данни
                    while(rset.next()){
                        int id = rset.getInt("id");
                        String title = rset.getString("game_title");
                        String publisher = rset.getString("game_publisher");
                        double price = rset.getDouble("price");
                        String verdict = rset.getString("verdict");
                        //Колекция за текущия ред
                        Vector<String>currentRow = new Vector<>();
                        currentRow.add(id+"");
                        currentRow.add(title);
                        currentRow.add(publisher);
                        currentRow.add(price+"");
                        currentRow.add(verdict);


                        data.add(currentRow);
                    }

                    return new DefaultTableModel(data, columnNames);
                } catch (SQLException ex){
                    JOptionPane.showMessageDialog(scrollPane, ex.toString());
            }

            return null;

        }
        //Обновяване на таблицата
        private void refreshTable(){
            table.setModel(selectData());
        }
        
        //Създаване на UI за вмъкване на данни
        private void createNew(){
            //Прозореца
            JFrame frame = new JFrame("Create new");
            //Какво се случва когато прозорецът се затвори
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            //Компоненти и поставянето им в прозореца-labels и съответните им текстови полета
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
            JTextField tfverdict = new JTextField(15);
            contentPane.add(tfverdict);

            Button bInsert = new Button("Вмъкни");
            //действие за вмъкване на данни в таблицата
            bInsert.addActionListener(new ActionListener(){
                @Override
                public void actionPerformed(ActionEvent e){
                    try{
                        if (insertData(Integer.parseInt(tfId.getText()), tfTitle.getText(),tfpublisher.getText(),
                        Float.parseFloat(tfPrice.getText()),tfverdict.getText())){
                            frame.dispose();
                        }
                    }catch(Exception ex){
                        JOptionPane.showMessageDialog(scrollPane, ex.toString());
                    }
                }
            });
            contentPane.add(bInsert);
            frame.add(contentPane);
            //Размер на прозореца
            frame.pack();
            //Показване на прозореца
            frame.setVisible(true);
        }

        //Изтриване на избран ред
        private void deleteRow(){
            try(
                Connection conn = DriverManager.getConnection(connectionUrl);){
                    //заявка за изтриване
                String sqlInsert="DELETE FROM games WHERE id = ?";
                int row =table.getSelectedRow()+1;
                int id = Integer.parseInt(table.getModel().getValueAt(row,0).toString());
                        PreparedStatement pstmt = conn.prepareStatement(sqlInsert);
                        pstmt.setInt(1,id);

                        pstmt.executeUpdate();
                        pstmt.close();

                }catch(SQLException ex){
                    JOptionPane.showMessageDialog(scrollPane, ex.toString());
                }
            }
            //вмъкване на нов ред в таблицата
        private boolean insertData(int id, String title, String publisher, float price, String verdict){
            try(
                Connection conn = DriverManager.getConnection(connectionUrl);){

                    String sqlInsert ="insert into games (id,game_title,game_publisher,price,verdict)"+"values (?, ?, ?, ?, ?)";
                    PreparedStatement pstmt = conn.prepareStatement(sqlInsert);
                    pstmt.setInt(1,id);
                    pstmt.setString(2,title);
                    pstmt.setString(3, publisher);
                    pstmt.setFloat(4, price);
                    pstmt.setString(5, verdict);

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

