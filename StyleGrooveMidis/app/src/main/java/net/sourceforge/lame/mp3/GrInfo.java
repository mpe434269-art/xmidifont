package net.sourceforge.lame.mp3;

/* JADX INFO: loaded from: classes8.dex */
public final class GrInfo {
    int big_values;
    int block_type;
    int count1;
    int count1bits;
    int count1table_select;
    int global_gain;
    int max_nonzero_coeff;
    int mixed_block_flag;
    int part2_3_length;
    int part2_length;
    int preflag;
    int psy_lmax;
    int psymax;
    int region0_count;
    int region1_count;
    int scalefac_compress;
    int scalefac_scale;
    int sfb_lmax;
    int[] sfb_partition_table;
    int sfb_smin;
    int sfbdivide;
    int sfbmax;
    float xrpow_max;
    float[] xr = new float[Encoder.ENCDELAY];
    int[] l3_enc = new int[Encoder.ENCDELAY];
    int[] scalefac = new int[39];
    int[] table_select = new int[3];
    int[] subblock_gain = new int[4];
    int[] width = new int[39];
    int[] window = new int[39];
    int[] slen = new int[4];

    public final void assign(GrInfo other) {
        this.xr = (float[]) other.xr.clone();
        this.l3_enc = (int[]) other.l3_enc.clone();
        this.scalefac = (int[]) other.scalefac.clone();
        this.xrpow_max = other.xrpow_max;
        this.part2_3_length = other.part2_3_length;
        this.big_values = other.big_values;
        this.count1 = other.count1;
        this.global_gain = other.global_gain;
        this.scalefac_compress = other.scalefac_compress;
        this.block_type = other.block_type;
        this.mixed_block_flag = other.mixed_block_flag;
        this.table_select = (int[]) other.table_select.clone();
        this.subblock_gain = (int[]) other.subblock_gain.clone();
        this.region0_count = other.region0_count;
        this.region1_count = other.region1_count;
        this.preflag = other.preflag;
        this.scalefac_scale = other.scalefac_scale;
        this.count1table_select = other.count1table_select;
        this.part2_length = other.part2_length;
        this.sfb_lmax = other.sfb_lmax;
        this.sfb_smin = other.sfb_smin;
        this.psy_lmax = other.psy_lmax;
        this.sfbmax = other.sfbmax;
        this.psymax = other.psymax;
        this.sfbdivide = other.sfbdivide;
        this.width = (int[]) other.width.clone();
        this.window = (int[]) other.window.clone();
        this.count1bits = other.count1bits;
        this.sfb_partition_table = (int[]) other.sfb_partition_table.clone();
        this.slen = (int[]) other.slen.clone();
        this.max_nonzero_coeff = other.max_nonzero_coeff;
    }
}
