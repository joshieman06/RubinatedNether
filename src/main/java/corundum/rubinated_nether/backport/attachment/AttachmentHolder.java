package corundum.rubinated_nether.backport.attachment;

import java.util.Map;

public interface AttachmentHolder {
	Map<AttachmentType<?>, Object> rn$attachments();
}
