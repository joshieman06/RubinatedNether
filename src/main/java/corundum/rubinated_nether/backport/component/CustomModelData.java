package corundum.rubinated_nether.backport.component;

public record CustomModelData(int value) {
	public static final CustomModelData DEFAULT = new CustomModelData(0);
}
