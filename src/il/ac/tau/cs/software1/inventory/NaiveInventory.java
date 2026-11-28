package il.ac.tau.cs.software1.inventory;

/*
 * A simple array-based Inventory (Question 6).
 */
public class NaiveInventory implements Inventory {

	private static final int INITIAL_CAPACITY = 100;

	//Some fields:
	private Collectible[] storage; //an array of Collectibles (it may be larger than the number of items actually stored)
	private int curr_count;//an int that counts how many items are actually stored

	public NaiveInventory() {
		this.storage = new Collectible[INITIAL_CAPACITY];
		this.curr_count = 0;
		
	}

	@Override
	public void collect(Collectible collectible) {
		int storage_count = (this.storage).length;
		if (storage_count == this.curr_count) {
			//if storage is full, duplicate the size by 2
			Collectible[] temp = new Collectible[storage_count * 2];
			for (int i = 0; i < storage_count; i++) {
				temp[i] = this.storage[i]; 
			}
			this.storage = temp;
		}
		//add the new item to the storage
		this.storage[this.curr_count] = collectible;
		this.curr_count += 1;	
	}

	@Override
	public float getTotalWeight() {
		float sumWeight = 0;
		for (int i = 0; i < this.curr_count; i++){
			sumWeight += this.storage[i].getWeight();
		}
		return sumWeight;
	}

	@Override
	public int getCurrentCount() {
		return this.curr_count;
	}

	// Returns the array of Collectibles that is stored in the field of this class
	public Collectible[] getCollArr() {
		return this.storage;
	}
}
