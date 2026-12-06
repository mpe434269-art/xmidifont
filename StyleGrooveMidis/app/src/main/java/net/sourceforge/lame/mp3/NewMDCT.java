package net.sourceforge.lame.mp3;

import java.util.Arrays;
import net.duceng.xsynth.Synth;

/* JADX INFO: loaded from: classes8.dex */
public class NewMDCT {
    private static final int NL = 36;
    private static final int NS = 12;
    private static final float[] enwindow = {-0.1482524f, 32.30814f, 296.40344f, 883.1345f, 11113.947f, 1057.2714f, 305.74026f, 30.825928f, 3.8533187f, 59.42901f, 709.59f, 5281.911f, -5829.6646f, -817.62933f, -76.916565f, -4.5942698f, 0.90634716f, 0.19603428f, -0.15466693f, 34.324387f, 301.80673f, 817.59955f, 11573.796f, 1181.252f, 321.59732f, 31.23202f, 3.7107093f, 53.650944f, 684.16736f, 5224.566f, -6366.3916f, -908.97656f, -89.83069f, -5.4113975f, 0.8206788f, 0.39018065f, -0.16070889f, 36.147034f, 304.11813f, 732.7429f, 11989.61f, 1300.0122f, 335.2849f, 31.488161f, 3.3738759f, 47.23224f, 652.7372f, 5132.414f, -6909.087f, -1001.99896f, -103.62186f, -6.104916f, 0.7416505f, 0.5805693f, -0.16636367f, 37.751648f, 303.01105f, 627.97473f, 12358.763f, 1412.278f, 346.74966f, 31.598288f, 3.1598632f, 40.578785f, 616.1671f, 5007.833f, -7454.04f, -1095.796f, -118.24411f, -6.8184686f, 0.6681786f, 0.76536685f, -0.17161769f, 39.11552f, 298.3413f, 503.5259f, 12679.589f, 1516.5822f, 355.98505f, 31.39524f, 2.916421f, 33.79717f, 574.89435f, 4853.2354f, -7997.57f, -1189.7623f, -133.64447f, -7.720277f, 0.5993769f, 0.9427935f, -0.17645824f, 40.218792f, 289.9982f, 359.32263f, 12950.259f, 1612.1014f, 362.85068f, 31.045921f, 2.822222f, 26.988861f, 529.89966f, 4671.3716f, -8535.899f, -1282.5898f, -149.58554f, -8.643495f, 0.53451115f, 1.1111405f, -0.3617474f, 41.0443f, 277.54633f, 195.6386f, 13169.438f, 1697.6434f, 367.40985f, 30.557037f, 2.5314734f, 20.070154f, 481.5021f, 4464.97f, -9065.369f, -1373.6284f, -166.16605f, -9.582893f, 0.47296476f, 1.2687865f, -0.36970684f, 41.393208f, 261.29358f, 12.935476f, 13336.131f, 1772.5087f, 369.76532f, 29.751324f, 2.4023192f, 13.304795f, 430.56158f, 4237.0566f, -9581.932f, -1461.6913f, -183.12733f, -10.71801f, 0.41421357f, 1.4142135f, -0.3767756f, 41.619484f, 241.05426f, -187.94664f, 13450.063f, 1836.1538f, 369.49088f, 29.001848f, 2.0714757f, 6.779591f, 377.77676f, 3990.3862f, -10081.71f, -1545.9475f, -200.37631f, -11.864482f, 0.35780573f, 1.5460209f, -0.38293672f, 41.151646f, 216.47685f, -406.15695f, 13511.137f, 1887.8076f, 367.30252f, 28.136213f, 1.9138807f, 0.38293672f, 323.85364f, 3728.1475f, -10561.233f, -1625.2025f, -217.62526f, -13.015432f, 0.3033467f, 1.6629392f, -0.5822629f, 40.35639f, 188.20071f, -640.2706f, 13519.214f, 1927.6023f, 362.81976f, 26.968822f, 1.7463819f, -5.626507f, 269.30167f, 3453.3862f, -11016.1455f, -1698.657f, -234.76587f, -14.163513f, 0.25048697f, 1.7638426f, -0.588718f, 39.23429f, 155.76096f, -889.24927f, 13475.471f, 1955.0535f, 356.44507f, 25.894953f, 1.5695032f, -11.181939f, 214.80882f, 3169.1638f, -11443.32f, -1765.1588f, -251.68909f, -15.49756f, 0.19891237f, 1.847759f, -0.7912582f, 37.393692f, 119.69948f, -1151.0957f, 13380.445f, 1970.3951f, 348.0196f, 24.731487f, 1.3850131f, -16.42141f, 161.05031f, 2878.3323f, -11838.991f, -1823.9858f, -268.2855f, -16.817245f, 0.148336f, 1.9138807f, -0.79606426f, 35.23221f, 80.01928f, -1424.0212f, 13235.794f, 1973.804f, 337.99088f, 23.28916f, 1.3934255f, -21.09967f, 108.483475f, 2583.7007f, -12199.726f, -1874.2781f, -284.2467f, -18.113697f, 0.0984914f, 1.9615705f, -0.9987954f, 32.56308f, 36.958363f, -1706.0753f, 13043.287f, 1965.383f, 326.4318f, 22.175018f, 1.1986383f, -25.371246f, 57.535057f, 2288.419f, -12522.674f, -1914.84f, -299.2624f, -19.378056f, 0.04912685f, 1.9903694f, 10612.803f, 5302.158f, 929.77625f, 728.8011f, 288.09766f, 64.91738f, 30.125004f, 4.1014566f, 12804.798f, 1945.5516f, 313.4245f, 20.801594f, 1995.1556f, 9.000838f, -29.20218f};
    private static final float[][] win = {new float[]{2.3821917E-13f, 6.423306E-13f, 9.400849E-13f, 1.122435E-12f, 1.1838404E-12f, 1.122435E-12f, 9.400849E-13f, 6.423306E-13f, 2.3821917E-13f, 5.456116E-12f, 4.8789852E-12f, 4.240449E-12f, 3.559909E-12f, 2.8580434E-12f, 2.1561776E-12f, 1.4756378E-12f, 8.371015E-13f, 2.5997062E-13f, -5.456116E-12f, -4.8789852E-12f, -4.240449E-12f, -3.559909E-12f, -2.8580434E-12f, -2.1561776E-12f, -1.4756378E-12f, -8.371015E-13f, -2.5997062E-13f, -2.3821917E-13f, -6.423306E-13f, -9.400849E-13f, -1.122435E-12f, -1.1838404E-12f, -1.122435E-12f, -9.400849E-13f, -6.423306E-13f, -2.3821917E-13f}, new float[]{2.3821917E-13f, 6.423306E-13f, 9.400849E-13f, 1.122435E-12f, 1.1838404E-12f, 1.122435E-12f, 9.400849E-13f, 6.423306E-13f, 2.3821917E-13f, 5.456116E-12f, 4.8789852E-12f, 4.240449E-12f, 3.559909E-12f, 2.8580434E-12f, 2.1561776E-12f, 1.4756378E-12f, 8.371015E-13f, 2.5997062E-13f, -5.461314E-12f, -4.9210857E-12f, -4.343405E-12f, -3.7326683E-12f, -3.093524E-12f, -2.4308357E-12f, -1.734679E-12f, -9.748254E-13f, -2.797435E-13f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, -2.2837483E-13f, -4.037859E-13f, -2.1465475E-13f}, new float[]{0.1316525f, 0.41421357f, 0.767327f, 1.0913085f, 1.3032254f, 1.5696856f, 1.9209821f, 2.4142137f, 3.1715949f, 4.5107083f, 7.595754f, 22.903765f, 0.9848077f, 0.64278764f, 0.34202015f, 0.9396926f, -0.17364818f, -0.76604444f, 0.8660254f, 0.5f, -0.51449573f, -0.47173196f, -0.31337744f, -0.1819132f, -0.09457419f, -0.040965583f, -0.014198569f, -0.0036999746f, 0.8574929f, 0.881742f, 0.94962865f, 0.9833146f, 0.9955178f, 0.9991606f, 0.9998992f, 0.99999315f}, new float[]{0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 2.2837483E-13f, 4.037859E-13f, 2.1465475E-13f, 5.461314E-12f, 4.9210857E-12f, 4.343405E-12f, 3.7326683E-12f, 3.093524E-12f, 2.4308357E-12f, 1.734679E-12f, 9.748254E-13f, 2.797435E-13f, -5.456116E-12f, -4.8789852E-12f, -4.240449E-12f, -3.559909E-12f, -2.8580434E-12f, -2.1561776E-12f, -1.4756378E-12f, -8.371015E-13f, -2.5997062E-13f, -2.3821917E-13f, -6.423306E-13f, -9.400849E-13f, -1.122435E-12f, -1.1838404E-12f, -1.122435E-12f, -9.400849E-13f, -6.423306E-13f, -2.3821917E-13f}};
    private static final float[] tantab_l = win[2];
    private static final float[] cx = win[2];
    private static final float[] ca = win[2];
    private static final float[] cs = win[2];
    private static final int[] order = {0, 1, 16, 17, 8, 9, 24, 25, 4, 5, 20, 21, 12, 13, 28, 29, 2, 3, 18, 19, 10, 11, 26, 27, 6, 7, 22, 23, 14, 15, 30, 31};

    private void window_subband(float[] x1, int x1Pos, float[] a) {
        int wp = 10;
        int x2 = ((x1Pos + 238) - 14) - 286;
        for (int i = -15; i < 0; i++) {
            float w = enwindow[wp - 10];
            float s = x1[x2 - 224] * w;
            float t = x1[x1Pos + 224] * w;
            float w2 = enwindow[wp - 9];
            float s2 = s + (x1[x2 - 160] * w2);
            float t2 = t + (x1[x1Pos + 160] * w2);
            float w3 = enwindow[wp - 8];
            float s3 = s2 + (x1[x2 - 96] * w3);
            float t3 = t2 + (x1[x1Pos + 96] * w3);
            float w4 = enwindow[wp - 7];
            float s4 = s3 + (x1[x2 - 32] * w4);
            float t4 = t3 + (x1[x1Pos + 32] * w4);
            float w5 = enwindow[wp - 6];
            float s5 = s4 + (x1[x2 + 32] * w5);
            float t5 = t4 + (x1[x1Pos - 32] * w5);
            float w6 = enwindow[wp - 5];
            float s6 = s5 + (x1[x2 + 96] * w6);
            float t6 = t5 + (x1[x1Pos - 96] * w6);
            float w7 = enwindow[wp - 4];
            float s7 = s6 + (x1[x2 + 160] * w7);
            float t7 = t6 + (x1[x1Pos - 160] * w7);
            float w8 = enwindow[wp - 3];
            float s8 = s7 + (x1[x2 + 224] * w8);
            float t8 = t7 + (x1[x1Pos - 224] * w8);
            float w9 = enwindow[wp - 2];
            float s9 = s8 + (x1[x1Pos - 256] * w9);
            float t9 = t8 - (x1[x2 + 256] * w9);
            float w10 = enwindow[wp - 1];
            float s10 = s9 + (x1[x1Pos - 192] * w10);
            float t10 = t9 - (x1[x2 + 192] * w10);
            float w11 = enwindow[wp + 0];
            float s11 = s10 + (x1[x1Pos - 128] * w11);
            float t11 = t10 - (x1[x2 + Synth.WAH_PROGRAM] * w11);
            float w12 = enwindow[wp + 1];
            float s12 = s11 + (x1[x1Pos - 64] * w12);
            float t12 = t11 - (x1[x2 + 64] * w12);
            float w13 = enwindow[wp + 2];
            float s13 = s12 + (x1[x1Pos + 0] * w13);
            float t13 = t12 - (x1[x2 + 0] * w13);
            float w14 = enwindow[wp + 3];
            float s14 = s13 + (x1[x1Pos + 64] * w14);
            float t14 = t13 - (x1[x2 - 64] * w14);
            float w15 = enwindow[wp + 4];
            float s15 = s14 + (x1[x1Pos + Synth.WAH_PROGRAM] * w15);
            float t15 = t14 - (x1[x2 - 128] * w15);
            float w16 = enwindow[wp + 5];
            float s16 = s15 + (x1[x1Pos + 192] * w16);
            float t16 = t15 - (x1[x2 - 192] * w16);
            float s17 = s16 * enwindow[wp + 6];
            a[(i * 2) + 30] = t16 + s17;
            a[(i * 2) + 31] = enwindow[wp + 7] * (t16 - s17);
            wp += 18;
            x1Pos--;
            x2++;
        }
        int i2 = x1Pos - 16;
        float t17 = x1[i2] * enwindow[wp - 10];
        float s18 = x1[x1Pos - 32] * enwindow[wp - 2];
        float t18 = t17 + ((x1[x1Pos - 48] - x1[x1Pos + 16]) * enwindow[wp - 9]);
        float s19 = s18 + (x1[x1Pos - 96] * enwindow[wp - 1]);
        float t19 = t18 + ((x1[x1Pos - 80] + x1[x1Pos + 48]) * enwindow[wp - 8]);
        float s20 = s19 + (x1[x1Pos - 160] * enwindow[wp + 0]);
        float t20 = t19 + ((x1[x1Pos - 112] - x1[x1Pos + 80]) * enwindow[wp - 7]);
        float s21 = s20 + (x1[x1Pos - 224] * enwindow[wp + 1]);
        float t21 = t20 + ((x1[x1Pos - 144] + x1[x1Pos + 112]) * enwindow[wp - 6]);
        float s22 = s21 - (x1[x1Pos + 32] * enwindow[wp + 2]);
        float t22 = t21 + ((x1[x1Pos - 176] - x1[x1Pos + 144]) * enwindow[wp - 5]);
        float s23 = s22 - (x1[x1Pos + 96] * enwindow[wp + 3]);
        float t23 = t22 + ((x1[x1Pos - 208] + x1[x1Pos + 176]) * enwindow[wp - 4]);
        float s24 = s23 - (x1[x1Pos + 160] * enwindow[wp + 4]);
        float t24 = t23 + ((x1[x1Pos - 240] - x1[x1Pos + 208]) * enwindow[wp - 3]);
        float s25 = s24 - x1[x1Pos + 224];
        float u = s25 - t24;
        float v = s25 + t24;
        float t25 = a[14];
        float s26 = a[15] - t25;
        a[31] = v + t25;
        a[30] = u + s26;
        a[15] = u - s26;
        a[14] = v - t25;
        float xr = a[28] - a[0];
        a[0] = a[0] + a[28];
        a[28] = enwindow[(wp - 36) + 7] * xr;
        float xr2 = a[29] - a[1];
        a[1] = a[1] + a[29];
        a[29] = enwindow[(wp - 36) + 7] * xr2;
        float xr3 = a[26] - a[2];
        a[2] = a[2] + a[26];
        a[26] = enwindow[(wp - 72) + 7] * xr3;
        float xr4 = a[27] - a[3];
        a[3] = a[3] + a[27];
        a[27] = enwindow[(wp - 72) + 7] * xr4;
        float xr5 = a[24] - a[4];
        a[4] = a[4] + a[24];
        a[24] = enwindow[(wp - 108) + 7] * xr5;
        float xr6 = a[25] - a[5];
        a[5] = a[5] + a[25];
        a[25] = enwindow[(wp - 108) + 7] * xr6;
        float xr7 = a[22] - a[6];
        a[6] = a[6] + a[22];
        a[22] = 1.4142135f * xr7;
        float xr8 = a[23] - a[7];
        a[7] = a[7] + a[23];
        a[23] = (1.4142135f * xr8) - a[7];
        a[7] = a[7] - a[6];
        a[22] = a[22] - a[7];
        a[23] = a[23] - a[22];
        float xr9 = a[6];
        a[6] = a[31] - xr9;
        a[31] = a[31] + xr9;
        float xr10 = a[7];
        a[7] = a[30] - xr10;
        a[30] = a[30] + xr10;
        float xr11 = a[22];
        a[22] = a[15] - xr11;
        a[15] = a[15] + xr11;
        float xr12 = a[23];
        a[23] = a[14] - xr12;
        a[14] = a[14] + xr12;
        float xr13 = a[20] - a[8];
        a[8] = a[8] + a[20];
        a[20] = enwindow[(wp - 180) + 7] * xr13;
        float xr14 = a[21] - a[9];
        a[9] = a[9] + a[21];
        a[21] = enwindow[(wp - 180) + 7] * xr14;
        float xr15 = a[18] - a[10];
        a[10] = a[10] + a[18];
        a[18] = enwindow[(wp - 216) + 7] * xr15;
        float xr16 = a[19] - a[11];
        a[11] = a[11] + a[19];
        a[19] = enwindow[(wp - 216) + 7] * xr16;
        float xr17 = a[16] - a[12];
        a[12] = a[12] + a[16];
        a[16] = enwindow[(wp - 252) + 7] * xr17;
        float xr18 = a[17] - a[13];
        a[13] = a[13] + a[17];
        a[17] = enwindow[(wp - 252) + 7] * xr18;
        float xr19 = (-a[20]) + a[24];
        a[20] = a[20] + a[24];
        a[24] = enwindow[(wp - 216) + 7] * xr19;
        float xr20 = (-a[21]) + a[25];
        a[21] = a[21] + a[25];
        a[25] = enwindow[(wp - 216) + 7] * xr20;
        float xr21 = a[4] - a[8];
        a[4] = a[4] + a[8];
        a[8] = enwindow[(wp - 216) + 7] * xr21;
        float xr22 = a[5] - a[9];
        a[5] = a[5] + a[9];
        a[9] = enwindow[(wp - 216) + 7] * xr22;
        float xr23 = a[0] - a[12];
        a[0] = a[0] + a[12];
        a[12] = enwindow[(wp - 72) + 7] * xr23;
        float xr24 = a[1] - a[13];
        a[1] = a[1] + a[13];
        a[13] = enwindow[(wp - 72) + 7] * xr24;
        float xr25 = a[16] - a[28];
        a[16] = a[16] + a[28];
        a[28] = enwindow[(wp - 72) + 7] * xr25;
        float xr26 = (-a[17]) + a[29];
        a[17] = a[17] + a[29];
        a[29] = enwindow[(wp - 72) + 7] * xr26;
        float xr27 = (a[2] - a[10]) * 1.4142135f;
        a[2] = a[2] + a[10];
        a[10] = xr27;
        float xr28 = (a[3] - a[11]) * 1.4142135f;
        a[3] = a[3] + a[11];
        a[11] = xr28;
        float xr29 = ((-a[18]) + a[26]) * 1.4142135f;
        a[18] = a[18] + a[26];
        a[26] = xr29 - a[18];
        float xr30 = ((-a[19]) + a[27]) * 1.4142135f;
        a[19] = a[19] + a[27];
        a[27] = xr30 - a[19];
        float xr31 = a[2];
        a[19] = a[19] - a[3];
        a[3] = a[3] - xr31;
        a[2] = a[31] - xr31;
        a[31] = a[31] + xr31;
        float xr32 = a[3];
        a[11] = a[11] - a[19];
        a[18] = a[18] - xr32;
        a[3] = a[30] - xr32;
        a[30] = a[30] + xr32;
        float xr33 = a[18];
        a[27] = a[27] - a[11];
        a[19] = a[19] - xr33;
        a[18] = a[15] - xr33;
        a[15] = a[15] + xr33;
        float xr34 = a[19];
        a[10] = a[10] - xr34;
        a[19] = a[14] - xr34;
        a[14] = a[14] + xr34;
        float xr35 = a[10];
        a[11] = a[11] - xr35;
        a[10] = a[23] - xr35;
        a[23] = a[23] + xr35;
        float xr36 = a[11];
        a[26] = a[26] - xr36;
        a[11] = a[22] - xr36;
        a[22] = a[22] + xr36;
        float xr37 = a[26];
        a[27] = a[27] - xr37;
        a[26] = a[7] - xr37;
        a[7] = a[7] + xr37;
        float xr38 = a[27];
        a[27] = a[6] - xr38;
        a[6] = a[6] + xr38;
        float xr39 = (a[0] - a[4]) * 1.4142135f;
        a[0] = a[0] + a[4];
        a[4] = xr39;
        float xr40 = (a[1] - a[5]) * 1.4142135f;
        a[1] = a[1] + a[5];
        a[5] = xr40;
        float xr41 = (a[16] - a[20]) * 1.4142135f;
        a[16] = a[16] + a[20];
        a[20] = xr41;
        float xr42 = (a[17] - a[21]) * 1.4142135f;
        a[17] = a[17] + a[21];
        a[21] = xr42;
        float xr43 = (a[8] - a[12]) * (-1.4142135f);
        a[8] = a[8] + a[12];
        a[12] = xr43 - a[8];
        float xr44 = (a[9] - a[13]) * (-1.4142135f);
        a[9] = a[9] + a[13];
        a[13] = xr44 - a[9];
        float xr45 = (a[25] - a[29]) * (-1.4142135f);
        a[25] = a[25] + a[29];
        a[29] = xr45 - a[25];
        float xr46 = (a[24] + a[28]) * (-1.4142135f);
        a[24] = a[24] - a[28];
        a[28] = xr46 - a[24];
        float xr47 = a[24] - a[16];
        a[24] = xr47;
        float xr48 = a[20] - xr47;
        a[20] = xr48;
        a[28] = a[28] - xr48;
        float xr49 = a[25] - a[17];
        a[25] = xr49;
        float xr50 = a[21] - xr49;
        a[21] = xr50;
        a[29] = a[29] - xr50;
        float xr51 = a[17] - a[1];
        a[17] = xr51;
        float xr52 = a[9] - xr51;
        a[9] = xr52;
        float xr53 = a[25] - xr52;
        a[25] = xr53;
        float xr54 = a[5] - xr53;
        a[5] = xr54;
        float xr55 = a[21] - xr54;
        a[21] = xr55;
        float xr56 = a[13] - xr55;
        a[13] = xr56;
        a[29] = a[29] - xr56;
        float xr57 = a[1] - a[0];
        a[1] = xr57;
        float xr58 = a[16] - xr57;
        a[16] = xr58;
        float xr59 = a[17] - xr58;
        a[17] = xr59;
        float xr60 = a[8] - xr59;
        a[8] = xr60;
        float xr61 = a[9] - xr60;
        a[9] = xr61;
        float xr62 = a[24] - xr61;
        a[24] = xr62;
        float xr63 = a[25] - xr62;
        a[25] = xr63;
        float xr64 = a[4] - xr63;
        a[4] = xr64;
        float xr65 = a[5] - xr64;
        a[5] = xr65;
        float xr66 = a[20] - xr65;
        a[20] = xr66;
        float xr67 = a[21] - xr66;
        a[21] = xr67;
        float xr68 = a[12] - xr67;
        a[12] = xr68;
        float xr69 = a[13] - xr68;
        a[13] = xr69;
        float xr70 = a[28] - xr69;
        a[28] = xr70;
        a[29] = a[29] - xr70;
        float xr71 = a[0];
        a[0] = a[0] + a[31];
        a[31] = a[31] - xr71;
        float xr72 = a[1];
        a[1] = a[1] + a[30];
        a[30] = a[30] - xr72;
        float xr73 = a[16];
        a[16] = a[16] + a[15];
        a[15] = a[15] - xr73;
        float xr74 = a[17];
        a[17] = a[17] + a[14];
        a[14] = a[14] - xr74;
        float xr75 = a[8];
        a[8] = a[8] + a[23];
        a[23] = a[23] - xr75;
        float xr76 = a[9];
        a[9] = a[9] + a[22];
        a[22] = a[22] - xr76;
        float xr77 = a[24];
        a[24] = a[24] + a[7];
        a[7] = a[7] - xr77;
        float xr78 = a[25];
        a[25] = a[25] + a[6];
        a[6] = a[6] - xr78;
        float xr79 = a[4];
        a[4] = a[4] + a[27];
        a[27] = a[27] - xr79;
        float xr80 = a[5];
        a[5] = a[5] + a[26];
        a[26] = a[26] - xr80;
        float xr81 = a[20];
        a[20] = a[20] + a[11];
        a[11] = a[11] - xr81;
        float xr82 = a[21];
        a[21] = a[21] + a[10];
        a[10] = a[10] - xr82;
        float xr83 = a[12];
        a[12] = a[12] + a[19];
        a[19] = a[19] - xr83;
        float xr84 = a[13];
        a[13] = a[13] + a[18];
        a[18] = a[18] - xr84;
        float xr85 = a[28];
        a[28] = a[28] + a[3];
        a[3] = a[3] - xr85;
        float xr86 = a[29];
        a[29] = a[29] + a[2];
        a[2] = a[2] - xr86;
    }

    private void mdct_short(float[] inout, int inoutPos) {
        for (int l = 0; l < 3; l++) {
            float ts0 = (inout[inoutPos + 6] * win[2][0]) - inout[inoutPos + 15];
            float tc0 = (inout[inoutPos + 0] * win[2][2]) - inout[inoutPos + 9];
            float tc1 = ts0 + tc0;
            float tc2 = ts0 - tc0;
            float ts1 = (inout[inoutPos + 15] * win[2][0]) + inout[inoutPos + 6];
            float tc3 = (inout[inoutPos + 9] * win[2][2]) + inout[inoutPos + 0];
            float tc4 = ts1 + tc3;
            float ts2 = (-ts1) + tc3;
            float tc5 = ((inout[inoutPos + 3] * win[2][1]) - inout[inoutPos + 12]) * 2.069978E-11f;
            float ts3 = ((inout[inoutPos + 12] * win[2][1]) + inout[inoutPos + 3]) * 2.069978E-11f;
            inout[inoutPos + 0] = (tc1 * 1.9075252E-11f) + tc5;
            inout[inoutPos + 15] = ((-tc4) * 1.9075252E-11f) + ts3;
            float tc6 = tc2 * 0.8660254f * 1.9075252E-11f;
            float ts4 = (tc4 * 0.5f * 1.9075252E-11f) + ts3;
            inout[inoutPos + 3] = tc6 - ts4;
            inout[inoutPos + 6] = tc6 + ts4;
            float tc7 = ((0.5f * tc1) * 1.9075252E-11f) - tc5;
            float ts5 = 0.8660254f * ts2 * 1.9075252E-11f;
            inout[inoutPos + 9] = tc7 + ts5;
            inout[inoutPos + 12] = tc7 - ts5;
            inoutPos++;
        }
    }

    final void mdct_long(float[] out, int outPos, float[] in) {
        float tc1 = in[17] - in[9];
        float tc3 = in[15] - in[11];
        float tc4 = in[14] - in[12];
        float ts5 = in[0] + in[8];
        float ts6 = in[1] + in[7];
        float ts7 = in[2] + in[6];
        float ts8 = in[3] + in[5];
        out[outPos + 17] = ((ts5 + ts7) - ts8) - (ts6 - in[4]);
        float st = (((ts5 + ts7) - ts8) * cx[19]) + (ts6 - in[4]);
        float ct = ((tc1 - tc3) - tc4) * cx[18];
        out[outPos + 5] = ct + st;
        out[outPos + 6] = ct - st;
        float tc2 = (in[16] - in[10]) * cx[18];
        float ts9 = (cx[19] * ts6) + in[4];
        float ct2 = (cx[12] * tc1) + tc2 + (cx[13] * tc3) + (cx[14] * tc4);
        float st2 = ((((-ts5) * cx[16]) + ts9) - (cx[17] * ts7)) + (cx[15] * ts8);
        out[outPos + 1] = ct2 + st2;
        out[outPos + 2] = ct2 - st2;
        float ct3 = (((cx[13] * tc1) - tc2) - (cx[14] * tc3)) + (cx[12] * tc4);
        float st3 = ((((-ts5) * cx[17]) + ts9) - (cx[15] * ts7)) + (cx[16] * ts8);
        out[outPos + 9] = ct3 + st3;
        out[outPos + 10] = ct3 - st3;
        float ct4 = (((cx[14] * tc1) - tc2) + (cx[12] * tc3)) - (cx[13] * tc4);
        float st4 = (((cx[15] * ts5) - ts9) + (cx[16] * ts7)) - (cx[17] * ts8);
        out[outPos + 13] = ct4 + st4;
        out[outPos + 14] = ct4 - st4;
        float ts1 = in[8] - in[0];
        float ts3 = in[6] - in[2];
        float ts4 = in[5] - in[3];
        float tc5 = in[17] + in[9];
        float tc6 = in[16] + in[10];
        float tc7 = in[15] + in[11];
        float tc8 = in[14] + in[12];
        out[outPos + 0] = tc5 + tc7 + tc8 + in[13] + tc6;
        float ct5 = (((tc5 + tc7) + tc8) * cx[19]) - (in[13] + tc6);
        float st5 = ((ts1 - ts3) + ts4) * cx[18];
        out[outPos + 11] = ct5 + st5;
        out[outPos + 12] = ct5 - st5;
        float ts2 = (in[7] - in[1]) * cx[18];
        float tc9 = in[13] - (cx[19] * tc6);
        float ct6 = ((cx[15] * tc5) - tc9) + (cx[16] * tc7) + (cx[17] * tc8);
        float st6 = (cx[14] * ts1) + ts2 + (cx[12] * ts3) + (cx[13] * ts4);
        out[outPos + 3] = ct6 + st6;
        out[outPos + 4] = ct6 - st6;
        float ct7 = ((((-tc5) * cx[17]) + tc9) - (cx[15] * tc7)) - (cx[16] * tc8);
        float st7 = (((cx[13] * ts1) + ts2) - (cx[14] * ts3)) - (cx[12] * ts4);
        out[outPos + 7] = ct7 + st7;
        out[outPos + 8] = ct7 - st7;
        float ct8 = ((((-tc5) * cx[16]) + tc9) - (cx[17] * tc7)) - (cx[15] * tc8);
        float st8 = (((cx[12] * ts1) - ts2) + (cx[13] * ts3)) - (cx[14] * ts4);
        out[outPos + 15] = ct8 + st8;
        out[outPos + 16] = ct8 - st8;
    }

    public final void mdct_sub48(LameInternalFlags gfc, float[] w0, float[] w1) {
        GrInfo gi;
        char c;
        float[] wk = w0;
        int wkPos = 286;
        for (int ch = 0; ch < gfc.channels_out; ch++) {
            int gr = 0;
            while (true) {
                if (gr >= gfc.mode_gr) {
                    break;
                }
                GrInfo gi2 = gfc.l3_side.tt[gr][ch];
                float[] mdct_enc = gi2.xr;
                int mdct_encPos = 0;
                float[][] samp = gfc.sb_sample[ch][1 - gr];
                int sampPos = 0;
                for (int k = 0; k < 9; k++) {
                    window_subband(wk, wkPos, samp[sampPos]);
                    window_subband(wk, wkPos + 32, samp[sampPos + 1]);
                    sampPos += 2;
                    wkPos += 64;
                    for (int band = 1; band < 32; band += 2) {
                        float[] fArr = samp[sampPos - 1];
                        fArr[band] = fArr[band] * (-1.0f);
                    }
                }
                int band2 = 0;
                for (int i = 32; band2 < i; i = 32) {
                    int type = gi2.block_type;
                    float[][] band0 = gfc.sb_sample[ch][gr];
                    float[][] band1 = gfc.sb_sample[ch][1 - gr];
                    float[] wk2 = wk;
                    if (gi2.mixed_block_flag != 0 && band2 < 2) {
                        type = 0;
                    }
                    int wkPos2 = wkPos;
                    if (gfc.amp_filter[band2] < 1.0E-12d) {
                        Arrays.fill(mdct_enc, mdct_encPos + 0, mdct_encPos + 18, 0.0f);
                        gi = gi2;
                        c = '\t';
                    } else {
                        if (gfc.amp_filter[band2] >= 1.0d) {
                            gi = gi2;
                        } else {
                            int k2 = 0;
                            while (k2 < 18) {
                                float[] fArr2 = band1[k2];
                                int i2 = order[band2];
                                fArr2[i2] = fArr2[i2] * gfc.amp_filter[band2];
                                k2++;
                                gi2 = gi2;
                            }
                            gi = gi2;
                        }
                        char c2 = 2;
                        if (type == 2) {
                            int k3 = -3;
                            while (k3 < 0) {
                                float w = win[c2][k3 + 3];
                                mdct_enc[(k3 * 3) + mdct_encPos + 9] = (band0[k3 + 9][order[band2]] * w) - band0[8 - k3][order[band2]];
                                mdct_enc[(k3 * 3) + mdct_encPos + 18] = (band0[14 - k3][order[band2]] * w) + band0[k3 + 15][order[band2]];
                                mdct_enc[(k3 * 3) + mdct_encPos + 10] = (band0[k3 + 15][order[band2]] * w) - band0[14 - k3][order[band2]];
                                mdct_enc[(k3 * 3) + mdct_encPos + 19] = (band1[2 - k3][order[band2]] * w) + band1[k3 + 3][order[band2]];
                                mdct_enc[(k3 * 3) + mdct_encPos + 11] = (band1[k3 + 3][order[band2]] * w) - band1[2 - k3][order[band2]];
                                mdct_enc[(k3 * 3) + mdct_encPos + 20] = (band1[8 - k3][order[band2]] * w) + band1[k3 + 9][order[band2]];
                                k3++;
                                c2 = 2;
                            }
                            mdct_short(mdct_enc, mdct_encPos);
                            c = '\t';
                        } else {
                            float[] work = new float[18];
                            for (int k4 = -9; k4 < 0; k4++) {
                                float a = (win[type][k4 + 27] * band1[k4 + 9][order[band2]]) + (win[type][k4 + NL] * band1[8 - k4][order[band2]]);
                                float b = (win[type][k4 + 9] * band0[k4 + 9][order[band2]]) - (win[type][k4 + 18] * band0[8 - k4][order[band2]]);
                                work[k4 + 9] = a - (tantab_l[(k4 + 3) + 9] * b);
                                work[k4 + 18] = (tantab_l[k4 + 3 + 9] * a) + b;
                            }
                            c = '\t';
                            mdct_long(mdct_enc, mdct_encPos, work);
                        }
                    }
                    if (type != 2 && band2 != 0) {
                        for (int k5 = 7; k5 >= 0; k5--) {
                            float bu = (mdct_enc[mdct_encPos + k5] * ca[k5 + 20]) + (mdct_enc[(mdct_encPos - 1) - k5] * cs[k5 + 28]);
                            float bd = (mdct_enc[mdct_encPos + k5] * cs[k5 + 28]) - (mdct_enc[(mdct_encPos - 1) - k5] * ca[k5 + 20]);
                            mdct_enc[(mdct_encPos - 1) - k5] = bu;
                            mdct_enc[mdct_encPos + k5] = bd;
                        }
                    }
                    band2++;
                    mdct_encPos += 18;
                    wk = wk2;
                    wkPos = wkPos2;
                    gi2 = gi;
                }
                gr++;
            }
            wk = w1;
            wkPos = 286;
            if (gfc.mode_gr == 1) {
                for (int i3 = 0; i3 < 18; i3++) {
                    System.arraycopy(gfc.sb_sample[ch][1][i3], 0, gfc.sb_sample[ch][0][i3], 0, 32);
                }
            }
        }
    }
}
