import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;
import java.io.IOException;
// 一样的只保留一个
public class DedupRed extends Reducer<Text, NullWritable, Text, NullWritable> {

    @Override
    protected void reduce(Text key, Iterable<NullWritable> vals, Context ctx)
            throws IOException, InterruptedException {
        ctx.write(key, NullWritable.get());
        ctx.getCounter("D", "OUT").increment(1);
    }
}
