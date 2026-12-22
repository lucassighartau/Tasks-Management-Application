package gui;

import javax.swing.*;
import java.awt.*;

public class View extends JFrame {

  private static final long serialVersionUID = 1L;
  private JPanel panel = new JPanel(new GridBagLayout());
  GridBagConstraints c = new GridBagConstraints();

  private JTextField idEmployeeTxt = new JTextField(15);
  private JTextField nameEmployee = new JTextField(15);
  private JButton adaugaAngajat = new JButton("Add Employee");

  private JTextField idTaskTxt = new JTextField(15);
  private JComboBox<String> taskCmb = new JComboBox<>(new String[]{"Simple","Complex"});
  private JTextField startH = new JTextField(8);
  private JTextField endH = new JTextField(8);
  private JButton adaugaTask = new JButton("Add Task");

  private JButton atribuieTask = new JButton("Assign Task");


  private JTable table = new JTable();
  private JScrollPane scrollPaneForTable = new JScrollPane(table);
  private JButton statistici = new JButton("Employee Statistics");


  private JButton modificareStatus = new JButton("Modify Status");

  private JButton statisticiUtily = new JButton("Utility Statistics");
  private JTable tableU = new JTable();
  private JScrollPane scrollPaneU = new JScrollPane(tableU);

  private JButton groupTaskBtn = new JButton("Group Tasks");
  private JButton pendingBtn = new JButton("Pending Tasks");
  private JComboBox<String> sortCmb = new JComboBox<>(new String[]{"Duration","ID","Type"});
   public View(String name)
   {
       super(name);
       this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
       this.setSize(1200,1000);

       panel.setBackground(new Color(30,30,50));
       c.insets = new Insets(10,10,10,10);
       c.fill = GridBagConstraints.HORIZONTAL;
       c.weightx = 1.0;

       Color pentruCasute = new Color(45,45,65);
       Color textDeschis = new Color(230,230,230);
       Color pentruButoane = new Color(70,70,90);
       JTextField[] casute = {idEmployeeTxt, nameEmployee, idTaskTxt, startH, endH};
       for(JTextField c : casute)
       {
           c.setBackground(pentruCasute);
           c.setForeground(textDeschis);
           c.setBorder(BorderFactory.createLineBorder(new Color(100,100,120)));
       }

       taskCmb.setBackground(pentruCasute);
       taskCmb.setForeground(textDeschis);
       sortCmb.setBackground(pentruCasute);
       sortCmb.setForeground(textDeschis);

       JButton[] butoane = {adaugaAngajat,adaugaTask,atribuieTask,modificareStatus, statistici, statisticiUtily, groupTaskBtn, pendingBtn};
       for(JButton b: butoane)
       {
           b.setBackground(pentruButoane);
           b.setForeground(textDeschis);
       }

       JTable[] tabele = {table, tableU};
       for(JTable t: tabele)
       {
           t.setBackground(pentruCasute);
           t.setForeground(textDeschis);
           t.setGridColor(new Color(70,70,190));

           t.getTableHeader().setBackground(new Color(20,20,80));
           t.getTableHeader().setForeground(Color.WHITE);
       }

       scrollPaneForTable.getViewport().setBackground(new Color(30,30,50));
       scrollPaneU.getViewport().setBackground(new Color(30,30,50));

       scrollPaneForTable.setBorder(BorderFactory.createEmptyBorder());
       scrollPaneU.setBorder(BorderFactory.createEmptyBorder());

       c.gridy = 0;
       c.gridx = 0;
       JLabel idEmpLabel = new JLabel("Employee ID");
       idEmpLabel.setForeground(new Color(200,200,200));
       panel.add(idEmpLabel,c);

       c.gridx = 1;
       panel.add(idEmployeeTxt,c);

       c.gridx = 2;
       JLabel nameEmpLabel = new JLabel("Employee Name");
       nameEmpLabel.setForeground(new Color(200,200,200));
       panel.add(nameEmpLabel,c);

       c.gridx = 3;
       panel.add(nameEmployee,c);

       c.gridx = 4;
       panel.add(adaugaAngajat,c);

       c.gridy = 1;
       c.gridx = 0;
       JLabel idTaskLabel = new JLabel("ID Task:");
       idTaskLabel.setForeground(new Color(200,200,200));
       panel.add(idTaskLabel,c);
       c.gridx = 1;
       panel.add(idTaskTxt,c);

       c.gridx = 2;
       panel.add(taskCmb, c);

       JPanel startEndPanel = new JPanel(new FlowLayout(FlowLayout.LEFT,5,0));
       startEndPanel.setBackground(new Color(40,40,60));

       JLabel startLabel = new JLabel("Start Time:");
       startLabel.setForeground(new Color(200,200,200));
       startEndPanel.add(startLabel);
       startEndPanel.add(startH);

       JLabel endLabel = new JLabel("End Time");
       endLabel.setForeground(new Color(200,200,200));
       startEndPanel.add(endLabel);
       startEndPanel.add(endH);

       c.gridy = 2;
       c.gridx = 1;
       c.gridwidth = 3;
       panel.add(startEndPanel,c);

       c.gridwidth = 1;
       c.gridx = 4;
       panel.add(adaugaTask,c);

       c.gridy = 3;

       c.gridx = 0;
       JLabel actionsLabel = new JLabel("Actions");
       actionsLabel.setForeground(new Color(200,200,200));
       panel.add(actionsLabel,c);

       c.gridx = 1;
       panel.add(atribuieTask,c);

       c.gridx = 2;
       panel.add(modificareStatus,c);

       c.gridy = 3;
       c.gridx = 3;
       panel.add(groupTaskBtn, c);

       c.gridy = 4;
       c.gridx = 0;
       c.gridwidth = 5;
       c.fill = GridBagConstraints.BOTH;
       c.weighty = 1.0;
       panel.add(scrollPaneForTable,c);

       c.gridy = 5; c.gridwidth = 1;
       c.fill = GridBagConstraints.HORIZONTAL;
       c.gridx = 0;
       panel.add(statistici,c);

       c.gridx = 1;
       panel.add(statisticiUtily,c);

       c.gridx = 2;
       panel.add(pendingBtn,c);

       c.gridx = 3;
       JLabel sortLabel = new JLabel("Sort pending by", SwingConstants.RIGHT);
       sortLabel.setForeground(new Color(200,200,200));
       panel.add(sortLabel,c);

       c.gridx = 4;
       panel.add(sortCmb,c);

       c.gridy = 6;
       c.gridx = 0;
       c.gridwidth = 5;
       c.fill = GridBagConstraints.BOTH;
       c.weighty = 1.0;
       panel.add(scrollPaneU,c);

       this.add(panel);

   }

    public void resetFields()
    {
        idEmployeeTxt.setText("");
        nameEmployee.setText("");
        idTaskTxt.setText("");
        startH.setText("");
        endH.setText("");
        taskCmb.setSelectedIndex(0);
    }

   public String getIdEmployee() { return idEmployeeTxt.getText();}
   public String getNameEmployee() { return nameEmployee.getText();}
   public String getIdTask() { return idTaskTxt.getText();}
   public String getTaskCmb() { return taskCmb.getSelectedItem().toString(); }
   public String getStartH() { return startH.getText();}
   public String getEndH() { return endH.getText();}


   public JButton getAdaugaAngajat() { return adaugaAngajat;}
   public JButton getAdaugaTask(){ return adaugaTask;}
   public JButton getAtribuieTask(){ return atribuieTask;}
   public JButton getModificareStatus(){ return modificareStatus;}
   public JButton getStatistici(){ return statistici;}
   public JButton getStatisticiUtily(){ return statisticiUtily;}public JButton getGroupTasksBtn() { return groupTaskBtn; }
    public JButton getPendingBtn() { return pendingBtn; }
    public String getSortCmb() { return sortCmb.getSelectedItem().toString(); }
    public JTable getTable() { return table;}
    public JTable getTableU()
   {
       return tableU;
   }

}
