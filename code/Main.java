import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.conf.Configured;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;
import org.apache.hadoop.util.Tool;
import org.apache.hadoop.util.ToolRunner;

// 主程序: 先合并再去重
public class Main extends Configured implements Tool {

    @Override
    public int run(String[] args) throws Exception {
        if (args.length < 2) {
            System.err.println("usage: hadoop jar mr.jar Main <in> <out>");
            return 1;
        }

        Configuration conf = getConf();
        FileSystem fs = FileSystem.get(conf);
        String in = args[0];
        String out = args[1];
        String tmp = out + "_tmp";

        conf.setBoolean("mapreduce.map.output.compress", true);

        // 合并
        System.out.println("[job1] merge...");

        if (fs.exists(new Path(tmp))) fs.delete(new Path(tmp), true);

        Job j1 = Job.getInstance(conf, "retail-merge");
        j1.setJarByClass(Main.class);
        j1.setMapperClass(MergeMap.class);
        j1.setReducerClass(MergeRed.class);
        j1.setMapOutputKeyClass(Text.class);
        j1.setMapOutputValueClass(Text.class);
        j1.setOutputKeyClass(Text.class);
        j1.setOutputValueClass(Text.class);
        FileInputFormat.addInputPath(j1, new Path(in));
        FileOutputFormat.setOutputPath(j1, new Path(tmp));
        j1.setNumReduceTasks(4);

        if (!j1.waitForCompletion(true)) {
            System.err.println("merge failed");
            return 1;
        }

        long prods = j1.getCounters().findCounter("M", "PROD").getValue();
        long trans = j1.getCounters().findCounter("M", "TRANS").getValue();
        long ok = j1.getCounters().findCounter("M", "OK").getValue();
        long ns = j1.getCounters().findCounter("M", "NO_SALE").getValue();
        System.out.println("products: " + prods + ", transactions: " + trans
                         + ", matched: " + ok + ", no_sale: " + ns);

        // 去重
        System.out.println("[job2] dedup...");

        if (fs.exists(new Path(out))) fs.delete(new Path(out), true);

        Job j2 = Job.getInstance(conf, "retail-dedup");
        j2.setJarByClass(Main.class);
        j2.setMapperClass(DedupMap.class);
        j2.setReducerClass(DedupRed.class);
        j2.setMapOutputKeyClass(Text.class);
        j2.setMapOutputValueClass(NullWritable.class);
        j2.setOutputKeyClass(Text.class);
        j2.setOutputValueClass(NullWritable.class);
        FileInputFormat.addInputPath(j2, new Path(tmp));
        FileOutputFormat.setOutputPath(j2, new Path(out));
        j2.setNumReduceTasks(2);

        if (!j2.waitForCompletion(true)) {
            System.err.println("dedup failed");
            return 1;
        }

        long dIn = j2.getCounters().findCounter("D", "IN").getValue();
        long dOut = j2.getCounters().findCounter("D", "OUT").getValue();

        fs.delete(new Path(tmp), true);

        System.out.println("\ndone");
        System.out.println("before dedup: " + dIn);
        System.out.println("after dedup: " + dOut);
        System.out.println("duplicates removed: " + (dIn - dOut));
        System.out.println("output: " + out);
        return 0;
    }

    public static void main(String[] args) throws Exception {
        System.exit(ToolRunner.run(new Main(), args));
    }
}
