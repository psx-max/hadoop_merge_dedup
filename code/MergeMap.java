import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.lib.input.FileSplit;
import java.io.IOException;

// 读两个文件, 打标签 P| 或 T|, 按stockCode送出去
public class MergeMap extends Mapper<LongWritable, Text, Text, Text> {

    private Text k = new Text();
    private Text v = new Text();
    private String fname;

    @Override
    protected void setup(Context ctx) throws IOException, InterruptedException {
        FileSplit sp = (FileSplit) ctx.getInputSplit();
        this.fname = sp.getPath().getName();

    @Override
    protected void map(LongWritable key, Text val, Context ctx)
            throws IOException, InterruptedException {
        String line = val.toString().trim();
        if (line.isEmpty()) return;
        try {
            if (fname.contains("product")) {
                if (line.startsWith("StockCode")) return;
                int p = line.indexOf(',');
                if (p == -1) return;
                String code = line.substring(0, p).trim();
                String desc = line.substring(p + 1).trim();
                if (code.isEmpty()) return;
                k.set(code);
                v.set("P|" + desc);
                ctx.write(k, v);
                ctx.getCounter("M", "PROD").increment(1);
            } else if (fname.contains("trans")) {
                // transactions.csv: InvoiceNo,StockCode,Quantity,InvoiceDate,UnitPrice,CustomerID,Country
                if (line.startsWith("InvoiceNo")) return;
                String[] f = line.split(",", 7); // 限制split数量, 因为Country可能有空格
                if (f.length < 7) return;
                String code = f[1].trim();
                if (code.isEmpty()) return;
                // 值: 发票号,数量,日期,单价,客户ID,国家
                String rest = f[0].trim() + "," + f[2].trim() + "," + f[3].trim() + ","
                            + f[4].trim() + "," + f[5].trim() + "," + f[6].trim();
                k.set(code);
                v.set("T|" + rest);
                ctx.write(k, v);
                ctx.getCounter("M", "TRANS").increment(1);
            }
        } catch (Exception e) {
            ctx.getCounter("M", "ERR").increment(1);
        }
    }
}
