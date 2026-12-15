package laptopfinder.model;

import java.util.LinkedHashMap;
import java.util.Map;

/** Satu baris data laptop. Objek ini tidak berubah setelah dibuat (semua field final). */
public final class Laptop {
    public final int id;
    public final String company;
    public final String product;
    public final String typeName;
    public final double inches;
    public final String screenResolution;
    public final String cpu;
    public final String ram;
    public final String memory;
    public final String gpu;
    public final String opSys;
    public final String weight;
    public final double priceEuros;
    /** Posisi data pada urutan asli dataset (sebelum diurutkan). */
    public final int originalIndex;
    /** Product yang sudah dinormalisasi (huruf kecil, spasi dirapikan). Dipakai untuk perbandingan. */
    public final String productKey;

    public Laptop(int id, String company, String product, String typeName, double inches,
                  String screenResolution, String cpu, String ram, String memory, String gpu,
                  String opSys, String weight, double priceEuros, int originalIndex, String productKey) {
        this.id = id;
        this.company = company;
        this.product = product;
        this.typeName = typeName;
        this.inches = inches;
        this.screenResolution = screenResolution;
        this.cpu = cpu;
        this.ram = ram;
        this.memory = memory;
        this.gpu = gpu;
        this.opSys = opSys;
        this.weight = weight;
        this.priceEuros = priceEuros;
        this.originalIndex = originalIndex;
        this.productKey = productKey;
    }

    /** Salinan laptop dengan id, product, productKey, dan originalIndex yang diganti. */
    public Laptop copyWith(int newId, String newProduct, String newProductKey, int newOriginalIndex) {
        return new Laptop(newId, company, newProduct, typeName, inches, screenResolution, cpu, ram,
                memory, gpu, opSys, weight, priceEuros, newOriginalIndex, newProductKey);
    }

    /** Bentuk yang dikirim ke frontend sebagai JSON. */
    public Map<String, Object> toMap() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", id);
        m.put("company", company);
        m.put("product", product);
        m.put("typeName", typeName);
        m.put("inches", inches);
        m.put("screenResolution", screenResolution);
        m.put("cpu", cpu);
        m.put("ram", ram);
        m.put("memory", memory);
        m.put("gpu", gpu);
        m.put("opSys", opSys);
        m.put("weight", weight);
        m.put("priceEuros", priceEuros);
        m.put("originalIndex", originalIndex);
        return m;
    }
}
