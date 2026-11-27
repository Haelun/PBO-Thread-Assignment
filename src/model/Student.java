package model;

/**
 * Model / POJO untuk tabel `students`.
 */
public class Student {

    private int    id;
    private String nim;
    private String name;
    private String major;

    // ── Konstruktor ──────────────────────────────────────────────────────────
    public Student() {}

    public Student(String nim, String name, String major) {
        this.nim   = nim;
        this.name  = name;
        this.major = major;
    }

    public Student(int id, String nim, String name, String major) {
        this.id    = id;
        this.nim   = nim;
        this.name  = name;
        this.major = major;
    }

    // ── Getters & Setters ────────────────────────────────────────────────────
    public int    getId()    { return id;    }
    public String getNim()   { return nim;   }
    public String getName()  { return name;  }
    public String getMajor() { return major; }

    public void setId(int id)       { this.id    = id;    }
    public void setNim(String nim)  { this.nim   = nim;   }
    public void setName(String n)   { this.name  = n;     }
    public void setMajor(String m)  { this.major = m;     }

    @Override
    public String toString() {
        return "[" + id + "] " + nim + " – " + name + " (" + major + ")";
    }
}
