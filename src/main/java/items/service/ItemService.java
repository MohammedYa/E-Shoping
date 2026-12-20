package items.service;

import java.util.List;
import items.model.Item;
public interface ItemService {
	List <Item>getItems();
	Item getItem(Long itemId);
	boolean addtem(Item item);
	boolean updatetem(Item item);
	boolean deleteItem(Long itemId);
	

}
