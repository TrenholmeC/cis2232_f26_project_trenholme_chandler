package ca.hccis.gradetracker.controllers;

import ca.hccis.gradetracker.jpa.entity.Item;
import org.springframework.ui.Model;
import ca.hccis.gradetracker.repositories.CodeValueRepository;
import ca.hccis.gradetracker.repositories.ItemRepository;
import ca.hccis.gradetracker.util.CisUtility;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.ArrayList;

/**
 * Base controller which control general functionality in the app.
 *
 * @since 20220624
 * @author BJM
 */
@Controller
public class BaseController {

    private final CodeValueRepository _cvr;
    private final ItemRepository _itemRepository;

    @Autowired
    public BaseController(ItemRepository itemRepository, CodeValueRepository cvr) {
        _itemRepository = itemRepository;
        _cvr = cvr;
    }

    /**
     * Send the user to the welcome view
     *
     * @since 20220624
     * @author BJM
     */
    @RequestMapping("/")
    public String home(HttpSession session, Model model) {


        //BJM 20200602 Issue#1 Set the current date in the session
        String currentDate = CisUtility.getCurrentDate("yyyy-MM-dd");
        session.setAttribute("currentDate", currentDate);

        //Only chart items that have actually been marked (actScore of -1 is the
        //sentinel for "not marked yet").
        ArrayList<Item> markedItems = new ArrayList<>();
        _itemRepository.findAll().forEach(item -> {
            if (item.getActScore() != null && item.getActScore() >= 0) {
                markedItems.add(item);
            }
        });
        markedItems.sort((a, b) -> a.getPercent().compareTo(b.getPercent()));
        model.addAttribute("items", markedItems);

        return "index";
    }

    /**
     * Send the user to the about view.
     *
     * @since 20220624
     * @author BJM
     */
    @RequestMapping("/about")
    public String about() {
        return "other/about";
    }
}
