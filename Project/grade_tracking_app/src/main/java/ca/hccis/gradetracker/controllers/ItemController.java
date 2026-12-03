package ca.hccis.gradetracker.controllers;

import ca.hccis.gradetracker.bo.ItemValidationBO;
import ca.hccis.gradetracker.jpa.entity.Item;
import ca.hccis.gradetracker.repositories.ItemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.Optional;

/**
 * Controller to administer CRUD operations for gradable items using Spring
 * Data JPA.
 *
 * @author TrenholmeC
 * @since 20261119
 */
@Controller
@RequestMapping("/item")
public class ItemController {

    private final ItemRepository _itemRepository;
    private static final Logger logger = LoggerFactory.getLogger(ItemController.class);

    @Autowired
    public ItemController(ItemRepository itemRepository) {
        _itemRepository = itemRepository;
    }

    /**
     * List all gradable items.
     *
     * @param model
     * @return list view
     */
    @RequestMapping("")
    public String home(Model model) {
        Iterable<Item> items = _itemRepository.findAll();
        model.addAttribute("items", items);
        return "item/list";
    }

    /**
     * Page to add a new item.
     *
     * @param model
     * @return add view
     */
    @RequestMapping("/add")
    public String add(Model model) {
        model.addAttribute("item", new Item());
        return "item/add";
    }

    /**
     * Page to edit an existing item.
     *
     * @param id    ID
     * @param model
     * @return add view pre-populated with the existing item, or the list view
     *         with an error message if the item could not be found
     */
    @RequestMapping("/edit/{id}")
    public String edit(@PathVariable int id, Model model) {
        Optional<Item> item = _itemRepository.findById(id);
        if (item.isPresent()) {
            model.addAttribute("item", item.get());
            return "item/add";
        }

        model.addAttribute("messageError", "Could not load the item");
        Iterable<Item> items = _itemRepository.findAll();
        model.addAttribute("items", items);
        return "item/list";
    }

    /**
     * Page to delete an item.
     *
     * @param id    ID
     * @param model
     * @return list view
     */
    @RequestMapping("/delete/{id}")
    public String delete(@PathVariable int id, Model model) {
        try {
            _itemRepository.deleteById(id);
            model.addAttribute("messageSuccess", "Item deleted");
        } catch (Exception e) {
            model.addAttribute("messageError", "Exception deleting item");
        }
        Iterable<Item> items = _itemRepository.findAll();
        model.addAttribute("items", items);
        return "item/list";
    }

    /**
     * Submit method that processes both add and edit form submissions.
     * Spring Data JPA validation (jakarta.validation annotations on the
     * Item entity) is applied here via @Valid, followed by the Sprint 5
     * business rules in {@link ItemValidationBO}.
     *
     * @param model
     * @param item           what is being added or modified
     * @param bindingResult  result of the validation
     * @return add view with errors, or redirect to the list view on success
     */
    @RequestMapping("/submit")
    public String submit(Model model, @Valid @ModelAttribute("item") Item item, BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            for (ObjectError error : bindingResult.getAllErrors()) {
                logger.debug(error.getObjectName() + "-" + error + "-" + error.getDefaultMessage());
            }
            model.addAttribute("item", item);
            return "item/add";
        }

        //Sprint 5 business validation
        ArrayList<String> businessValidationErrors = ItemValidationBO.validateAll(item);
        if (!businessValidationErrors.isEmpty()) {
            model.addAttribute("item", item);
            model.addAttribute("businessValidationErrors", businessValidationErrors);
            return "item/add";
        }

        //Percent is derived from the marks achieved over the total marks, rather than entered
        //directly. actScore of -1 means the item has not been marked yet.
        if (item.getActScore() >= 0 && item.getMaxScore() > 0) {
            item.setPercent(item.getActScore() / item.getMaxScore());
        } else {
            item.setPercent(-1f);
        }

        _itemRepository.save(item);
        return "redirect:/item";
    }
}
