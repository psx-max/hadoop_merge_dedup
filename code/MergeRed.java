import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;
import java.io.IOException;
import java.util.ArrayList;
// 同一stockCode的商品信息和所有交易记录拼一起
public class MergeRed extends Reducer<Text, Text, Text, Text> {

    private Text outv = new Text();

    @Override
    protected void reduce(Text key, Iterable<Text> vals, Context ctx)
            throws IOException, InterruptedException {

        String pinfo = null;              // 商品描述
        ArrayList<String> tlist = new ArrayList<>(); // 交易记录

        // 按标签分开放
        for (Text t : vals) {
            String s = t.toString();
            int idx = s.indexOf('|');
            if (idx == -1) continue;

            String tag = s.substring(0, idx);
            String data = s.substring(idx + 1);

            if (tag.equals("P")) {
                pinfo = data;
            } else if (tag.equals("T")) {
                tlist.add(data);
            }
        }

        // left join: 商品信息 + 每条交易
        if (pinfo != null) {
            if (!tlist.isEmpty()) {
                for (String tr : tlist) {
                    outv.set(pinfo + "\t" + tr);
                    ctx.write(key, outv);
                    ctx.getCounter("M", "OK").increment(1);
                }
            } else {
                // 没卖出去过的商品
                outv.set(pinfo + "\tN/A\tN/A\tN/A\tN/A\tN/A\tN/A");
                ctx.write(key, outv);
                ctx.getCounter("M", "NO_SALE").increment(1);
            }
        } else {
            // 有交易但没商品信息 (脏数据)
            for (String tr : tlist) {
                outv.set("NO_DESC\t" + tr);
                ctx.write(key, outv);
                ctx.getCounter("M", "NO_PROD").increment(1);
            }
        }
    }
}
