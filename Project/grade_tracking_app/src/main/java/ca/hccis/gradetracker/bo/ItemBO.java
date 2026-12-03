package ca.hccis.gradetracker.bo;

import ca.hccis.gradetracker.dao.ItemDAO;
import ca.hccis.gradetracker.entity.ClassAverageGrade;
import ca.hccis.gradetracker.entity.ItemTypeAverage;
import ca.hccis.gradetracker.util.CisUtilityFile;

import java.util.ArrayList;

public class ItemBO {

    /**
     * Process the average mark per item type for a given class name.
     *
     * @since 20261030
     * @author TrenholmeC
     */
    public ArrayList<ItemTypeAverage> processAverageMarkByTypeForClassName(String className) {

        //**********************************************************************
        // This could be done using the repository but there will be times when
        // jdbc will be useful.  For the reports, the requirements state that you
        // are to use jdbc to obtain the data for the report.
        //**********************************************************************
        ItemDAO itemDAO = new ItemDAO();
        ArrayList<ItemTypeAverage> itemTypeAverages = itemDAO.selectAverageMarkByTypeForClassName(className);

        //Also write the report to a file
        CisUtilityFile.writeReportToFile("itemTypeAverageReport", itemTypeAverages);

        return itemTypeAverages;
    }

    /**
     * Process the weighted average grade (0-100) for every class that has at least one
     * marked gradable item. Used to populate the report card print request.
     *
     * @since 20261129
     * @author TrenholmeC
     */
    public ArrayList<ClassAverageGrade> processAverageGradeByClassName() {

        ItemDAO itemDAO = new ItemDAO();
        return itemDAO.selectAverageGradeByClassName();
    }
}
