import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;
import java.io.IOException;
// 去重:shuffle把一样的放一起
public class DedupMap extends Mapper<LongWritable, Text, Text, NullWritable> {
    private Text k = new Text();
    @Override
    protected void map(LongWritable key, Text val, Context ctx)
            throws IOException, InterruptedException {
        String line = val.toString().trim();
        if (line.isEmpty()) return;
        k.set(line);
        ctx.write(k, NullWritable.get());
        ctx.getCounter("D", "IN").increment(1);
    }
}
