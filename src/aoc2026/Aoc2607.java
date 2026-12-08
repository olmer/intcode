package aoc2026;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Stack;
import tools.Parse;

public class Aoc2607 extends AbstractAoc {
  long part1(String[] in) {
    Map<String, List<Integer>> coords = new HashMap<>();
    Map<String, List<String>> distance = new HashMap<>();
    Map<String, List<String>> between = new HashMap<>();
    for (String s : in) {
      String[] ss = s.split(" ");
      if (s.contains("is at")) {
        coords.put(ss[0], Parse.integers(s));
      } else if (s.contains("is between")) {
        between.put(ss[0], List.of(ss[3], ss[5]));
      } else {
        distance.put(ss[0], List.of(ss[4], ss[2].split(",")[0], ss[2].split(",")[1]));
      }
    }
    Stack<String> stack = new Stack<>();
    String target = "SHOVEL";
    stack.push(target);
    while (!stack.empty()) {
      String next = stack.peek();
      if (coords.containsKey(next)) {
        if (next.equals(target)) {
          System.out.println(coords.get(target));
          break;
        }
        continue;
      }
      if (distance.containsKey(next)) { // distance to some point
        String neigh = distance.get(next).get(0);
        if (coords.containsKey(neigh)) {
          List<Integer> nc = coords.get(neigh);
          int x = nc.get(0) + Integer.valueOf(distance.get(next).get(1));
          int y = nc.get(1) + Integer.valueOf(distance.get(next).get(2));
          distance.remove(next);
          stack.pop();
          coords.put(next, List.of(x, y));
        } else { // find out coordinates of dependencies
          stack.push(neigh);
        }
      } else { // between
        String neigh1 = between.get(next).get(0);
        String neigh2 = between.get(next).get(1);
        if (!coords.containsKey(neigh1)) {
          stack.push(neigh1);
          continue;
        }
        if (!coords.containsKey(neigh2)) {
          stack.push(neigh2);
          continue;
        }
        int x1 = Integer.valueOf(coords.get(neigh1).get(0));
        int y1 = Integer.valueOf(coords.get(neigh1).get(1));
        int x2 = Integer.valueOf(coords.get(neigh2).get(0));
        int y2 = Integer.valueOf(coords.get(neigh2).get(1));
        int x = (x1 + x2) / 2;
        int y = (y1 + y2) / 2;
        between.remove(next);
        stack.pop();
        coords.put(next, List.of(x, y));
      }
    }
    System.out.println(coords.get(target));
    return 0;
  }

  static class Node {
    enum Type {
      AT,
      BETWEEN,
      BEAM,
      FROM
    }

    String name;
    Type type;
    List<String> links = new ArrayList<>();
    List<Node> children = new ArrayList<>();
    List<Integer> coords = new ArrayList<>();

    public Node(String n, Type t) {
      name = n;
      type = t;
    }

    public Node(String n, Type t, List<Integer> c) {
      name = n;
      type = t;
      coords = c;
    }
  }

  Set<String> visited = new HashSet<>();

  List<Integer> coords(String name, Map<String, List<Node>> map) {
    if (!visited.add(name)) {
      return List.of();
    }
    for (Node node : map.get(name)) {
      if (node.type == Node.Type.AT) {
        visited.remove(name);
        return node.coords;
      }

      if (node.type == Node.Type.BETWEEN) {
        List<Integer> coords1 = coords(node.links.get(0), map);
        List<Integer> coords2 = coords(node.links.get(1), map);
        if (coords1.isEmpty() || coords2.isEmpty()) continue;
        List<Integer> res = List.of(
            (coords1.get(0) + coords2.get(0)) / 2,
            (coords1.get(1) + coords2.get(1)) / 2
        );
        node.type = Node.Type.AT;
        node.coords = res;
        visited.remove(name);
        return res;
      } else if (node.type == Node.Type.BEAM) {
        List<Integer> coords1 = coords(node.links.get(0), map);
        List<Integer> coords2 = coords(node.links.get(1), map);
        if (coords1.isEmpty() || coords2.isEmpty()) continue;

        List<Integer> res = List.of(
            coords1.get(0) - (coords2.get(0) - coords1.get(0)),
            coords1.get(1) - (coords2.get(1) + coords1.get(1))
        );
        node.type = Node.Type.AT;
        node.coords = res;
        visited.remove(name);
        return res;
      } else if (node.type == Node.Type.FROM) {
        List<Integer> coords1 = coords(node.links.get(0), map);
        if (coords1.isEmpty()) continue;
        List<Integer> res = List.of(
            coords1.get(0) + node.coords.get(0),
            coords1.get(1) + node.coords.get(1)
        );
        node.type = Node.Type.AT;
        node.coords = res;
        visited.remove(name);
        return res;
      } else {
        throw new RuntimeException("?");
      }
    }
    return List.of();
  }

  long part2(String[] in) {
    Map<String, List<Node>> map = new HashMap<>();
    for (String s : in) {
      String[] ss = s.split(" ");
      String nodeName = ss[0];
      map.putIfAbsent(ss[0], new ArrayList<>());
      if (s.contains("is at")) {
        map.get(nodeName).add(new Node(nodeName, Node.Type.AT, Parse.integers(s)));
      } else if (s.contains("is between")) {
        Node n = new Node(nodeName, Node.Type.BETWEEN);
        n.links.addAll(List.of(ss[3], ss[5]));
        map.get(nodeName).add(n);

        n = new Node(ss[3], Node.Type.BEAM);
        n.links.addAll(List.of(ss[0], ss[5]));
        map.putIfAbsent(ss[3], new ArrayList<>());
        map.get(ss[3]).add(n);

        n = new Node(ss[5], Node.Type.BEAM);
        n.links.addAll(List.of(ss[0], ss[3]));
        map.putIfAbsent(ss[5], new ArrayList<>());
        map.get(ss[5]).add(n);

        // key would be left, then middle and right
        // second key is right, then middle and left
        // so distance is diff between middle and another one but in the other direction from the middle
      } else {
        int d1 = Integer.valueOf(ss[2].split(",")[0]);
        int d2 = Integer.valueOf(ss[2].split(",")[1]);
        Node n = new Node(nodeName, Node.Type.FROM, List.of(d1, d2));
        n.links.add(ss[4]);
        map.get(nodeName).add(n);

        map.putIfAbsent(ss[4], new ArrayList<>());
        n = new Node(ss[4], Node.Type.FROM, List.of(-1 * d1, -1 * d2));
        n.links.add(nodeName);
        map.get(ss[4]).add(n);
      }
    }
    String target = "X";
    List<Integer> res = coords("X", map);
    System.out.println(res);
    return 0;
  }

  public static void main(String[] args) {
    (new Aoc2607()).start();
  }

  @Override
  long getTestExpected1() {
    return 0;
  }

  @Override
  long getTestExpected2() {
    return 0;
  }

  @Override
  String getTestInput() {
    return "A is at 10606,13707\n" +
        "B is +17,-161 from A\n" +
        "C is -91,+60 from D\n" +
        "E is at 10379,13888\n" +
        "G is +0,-0 from H\n" +
        "SHOVEL is between F and C\n" +
        "F is at 9960,13817\n" +
        "X is at 9960,13817\n" +
        "D is between E and B";
  }

  @Override
  String getRealInput() {
    return "HKKD is between BRF and HWQR\n" +
        "SKPSCW is at 20512,17353\n" +
        "DSGRB is at 16487,18780\n" +
        "QD is +150,-70 from QSTC\n" +
        "DDDN is at 17370,19721\n" +
        "KSB is between F and DJ\n" +
        "JD is -22,-60 from DRVKCS\n" +
        "NR is +236,-119 from TJPDKJ\n" +
        "CTNSVD is between QTQD and FD\n" +
        "JBWR is between SD and QC\n" +
        "WQD is -124,-164 from VGWDR\n" +
        "FC is between JDD and BFTS\n" +
        "GGCK is at 18811,17046\n" +
        "MQTKJK is between DSBH and GDKP\n" +
        "VV is +247,-349 from RJ\n" +
        "FWT is at 15484,19675\n" +
        "TNFH is -141,-148 from PHM\n" +
        "GWBBJC is at 16477,18948\n" +
        "QTKGF is +39,-226 from VVH\n" +
        "PRGSKF is +112,+325 from RG\n" +
        "SRGQ is between KFQSR and QBJ\n" +
        "SCJTR is between RMSWSD and DHTQKH\n" +
        "WKTCG is between VDQTK and JBMPJ\n" +
        "PCBGTG is +20,-87 from FTK\n" +
        "CV is at 19496,17026\n" +
        "S is between DRPRGT and DN\n" +
        "BKKBRS is -38,+84 from NSDBWR\n" +
        "GBP is at 15734,19285\n" +
        "VSGH is -221,+151 from SGJH\n" +
        "HM is -205,-127 from VGCHFQ\n" +
        "CBGC is between FFKV and TTNBF\n" +
        "TNFH is -141,-148 from SFKNF\n" +
        "GPFN is between JH and NP\n" +
        "W is at 16690,18543\n" +
        "DRWT is between QRRHSH and RSGP\n" +
        "TKDCP is at 19486,17384\n" +
        "TRC is between PDS and PCBBR\n" +
        "TFNNP is -234,-141 from WBPGVW\n" +
        "GT is between QKR and KGQWD\n" +
        "JK is between QVV and FR\n" +
        "G is +44,+60 from KGTFG\n" +
        "VJM is +152,-32 from HFTN\n" +
        "BRFSS is between SJ and PDRSQH\n" +
        "PCVV is -205,-127 from VGCHFQ\n" +
        "SHK is -128,+217 from GDPVG\n" +
        "DJGFV is +169,+121 from WH\n" +
        "SG is -318,+111 from MPKG\n" +
        "HP is -254,+407 from GBK\n" +
        "SS is +225,+311 from DRWT\n" +
        "CB is between NQJKHD and GKP\n" +
        "FBPPC is +95,-53 from QJ\n" +
        "DWK is between PHM and MKTMM\n" +
        "WB is +89,+28 from TQKPVP\n" +
        "NP is -63,-205 from PGTN\n" +
        "TKHKTW is between VJT and NKKP\n" +
        "NT is at 16761,18732\n" +
        "GW is between WTSGC and FQ\n" +
        "BCSVVV is at 16582,19133\n" +
        "SV is at 16442,18971\n" +
        "DJGFV is -232,+53 from PTC\n" +
        "HK is between RSFHWB and WMJQ\n" +
        "KWBKPV is -318,+111 from MPKG\n" +
        "PCBN is between NWFSNP and BTVCB\n" +
        "SGJH is between MMNNCP and BQ\n" +
        "TGJSV is +26,-238 from DBFM\n" +
        "MGWTS is between MG and WTK\n" +
        "PCBBR is -250,-40 from JFBSDK\n" +
        "WBBBK is between KW and WKPS\n" +
        "NFBM is between JSNNT and PP\n" +
        "FKSJQ is between KQTB and VFJ\n" +
        "VKQSC is -161,-43 from FFFMN\n" +
        "HVVFSH is between FRT and CMSF\n" +
        "H is +3,-77 from QN\n" +
        "HMHBGT is between NCSPT and FSP\n" +
        "MKSJ is +49,-52 from WC\n" +
        "FPQJSC is between WPNF and NFFSWQ\n" +
        "HGH is between NKH and PG\n" +
        "VJDTQ is between NMQGSF and NHSDFG\n" +
        "FVTPDN is -49,+52 from WHPQQ\n" +
        "RHQ is +419,-47 from TGSJ\n" +
        "QBJ is +330,-154 from GGNNQJ\n" +
        "JMDBSG is +112,-23 from TT\n" +
        "CTVNCC is between HDDSNM and VVH\n" +
        "TTNBF is +147,-100 from WRC\n" +
        "MK is between MVCG and WQHSH\n" +
        "JDD is -153,-286 from SN\n" +
        "GJFS is between FKDN and CCSN\n" +
        "WGCRM is +291,-427 from PN\n" +
        "FPQJSC is between RRPNT and NHDDG\n" +
        "TDMVF is between PDHGK and BV\n" +
        "GGNNQJ is between NWB and HDDSNM\n" +
        "QGWVKD is -159,+89 from CB\n" +
        "RCRFPT is -212,+52 from PQ\n" +
        "RFD is +169,+121 from WH\n" +
        "KKNB is at 19614,18178\n" +
        "KJFK is +12,+193 from HTRSQ\n" +
        "MMCP is +233,+241 from HVVFSH\n" +
        "TFQTH is +96,-39 from QGD\n" +
        "BSKKB is at 19836,18022\n" +
        "MJH is between MCHFG and FF\n" +
        "PCBBR is between FRT and GWSJGB\n" +
        "VQF is between GWMHFB and GDJD\n" +
        "NJWMTN is -127,-201 from VSGH\n" +
        "C is between GT and QSPD\n" +
        "RKD is -76,+125 from SBJJH\n" +
        "NBKJDV is -14,-188 from PB\n" +
        "QD is between HJQCBB and MHQGW\n" +
        "GH is between BPV and MSTJ\n" +
        "BC is between WPTP and GR\n" +
        "SBSKDK is +76,+94 from BDS\n" +
        "SGR is between WTQP and NHSDFG\n" +
        "GV is +161,-65 from JGWDR\n" +
        "TJQ is +37,+292 from HKFTM\n" +
        "GDJK is between FF and MCHFG\n" +
        "KK is -108,-37 from NFMCM\n" +
        "PBBK is +82,+40 from WRPT\n" +
        "WD is between VMVRP and TDSHVM\n" +
        "BWCP is +337,-356 from DV\n" +
        "FSS is between PR and FBVM\n" +
        "VCMSD is at 21378,17065\n" +
        "PW is +387,+7 from WP\n" +
        "VRSB is +232,-151 from NPK\n" +
        "CMSQ is -281,-127 from RHHVW\n" +
        "RDGFQT is +69,+129 from JC\n" +
        "JNMDVQ is between THVR and FMRS\n" +
        "KWHBV is between MVQ and TKJ\n" +
        "BG is between HC and NF\n" +
        "GNQFJG is at 15584,20676\n" +
        "RDVSDH is between RRPNT and NHDDG\n" +
        "NTPHR is at 16847,19363\n" +
        "FTBNT is -35,-25 from JJGBP\n" +
        "KGPP is between DW and NKKWB\n" +
        "DWK is between MKTMM and SNJNGN\n" +
        "SQNWBS is between JJPSC and FVRHQS\n" +
        "DBFM is at 19360,17276\n" +
        "HRQFT is between DNJ and FJBN\n" +
        "MBFT is +223,-67 from KK\n" +
        "KKNB is +53,+7 from FFNW\n" +
        "FH is between WC and FVTPDN\n" +
        "T is +125,-52 from HMJWD\n" +
        "JT is -87,+13 from PR\n" +
        "P is at 15532,20306\n" +
        "JC is at 16853,18751\n" +
        "DRWC is between JKGCS and NH\n" +
        "TKRQG is -128,-150 from WS\n" +
        "GWMHFB is between MCQ and FMRS\n" +
        "QVBTKT is between BDS and HWSFQ\n" +
        "SKM is between HHQS and MCNDC\n" +
        "QBN is -85,+105 from RKPMF\n" +
        "VWFGQ is at 16553,19320\n" +
        "QDKKFT is at 19940,18998\n" +
        "JHR is between PDN and KQTB\n" +
        "TSMPVJ is between J and BG\n" +
        "SGPTV is between KD and PWHW\n" +
        "ND is -145,+188 from HHSSPW\n" +
        "PCVV is -149,+182 from BTNPKM\n" +
        "WFKQV is -15,+188 from WWN\n" +
        "PFG is +193,+175 from FMND\n" +
        "BTG is +125,-114 from MNSMBK\n" +
        "GGCK is between MSTJ and BPV\n" +
        "KF is at 19477,17272\n" +
        "QGWVKD is -159,+89 from QFPJWV\n" +
        "RWN is -277,+61 from TFQTH\n" +
        "MQMNHD is between VTQPD and KHTCSB\n" +
        "CF is +101,+108 from BNVT\n" +
        "JSQ is +349,-65 from WDD\n" +
        "CNDSB is between NKSC and NSDVTW\n" +
        "TQRWH is between JM and DRF\n" +
        "MSTHWD is +47,-64 from VWFGQ\n" +
        "PHQRGT is between TSW and PBK\n" +
        "MQTKJK is between SJC and GDKP\n" +
        "GQ is +127,-269 from GFDQFT\n" +
        "BJCNDH is +100,-115 from CQC\n" +
        "NKKP is +297,-429 from MR\n" +
        "SGPTSJ is +180,+239 from PSKMFC\n" +
        "KJRT is at 19438,18849\n" +
        "HWQR is between HHQS and MCNDC\n" +
        "CJ is between NHJ and GNCD\n" +
        "KFDG is -90,+264 from PCJGNT\n" +
        "TJQ is at 19758,17971\n" +
        "RVRFV is +6,+181 from GCNM\n" +
        "HHGK is -94,+351 from QHFSMB\n" +
        "SPNG is -50,+70 from DGFV\n" +
        "VPMTK is -68,-43 from FGNGCB\n" +
        "RGCF is at 19085,16559\n" +
        "FRWKFM is between RK and DDJJRR\n" +
        "KK is between DDWP and KPWDS\n" +
        "KJFK is +346,-89 from SBVGQH\n" +
        "CNWV is at 19117,17494\n" +
        "BGKR is between QKBM and QJFRR\n" +
        "FSQ is +192,-167 from NHC\n" +
        "BJVRGR is +419,-47 from TGSJ\n" +
        "FPB is between PG and NKH\n" +
        "RTSQTP is -76,+125 from SBJJH\n" +
        "CRB is between WQD and HGH\n" +
        "HDRW is at 19253,16223\n" +
        "HQG is between BS and FKFNG\n" +
        "TB is between CC and DRGWV\n" +
        "QTQD is +116,-252 from NMQPD\n" +
        "PCJGNT is between TJM and JWFP\n" +
        "RQBN is between GVT and WBKPB\n" +
        "CHSFD is at 18549,18134\n" +
        "TDSPJ is between FS and BWVQGQ\n" +
        "JQSQDP is between MGN and VMVRP\n" +
        "FK is at 19000,17232\n" +
        "FVMMF is between ST and KJRT\n" +
        "GTSFRR is between JNH and FVFGW\n" +
        "RWGC is between FJV and WTG\n" +
        "TC is between WKR and JFBSDK\n" +
        "GJ is -177,+198 from SPWH\n" +
        "GNFDN is between SJWBQF and DVPK\n" +
        "TNBP is between VDQTK and JBMPJ\n" +
        "FHV is +211,+179 from VBHSJD\n" +
        "KDH is -314,+29 from HQG\n" +
        "PHWJ is +302,+43 from MM\n" +
        "RQWRC is +89,-160 from KFHSC\n" +
        "HWTM is +212,+25 from WVWHDK\n" +
        "QPVMKN is -145,+188 from HHSSPW\n" +
        "TTC is between MFPT and TDCB\n" +
        "SS is at 20382,18833\n" +
        "BJVRGR is -165,+27 from NWPV\n" +
        "NH is at 19647,17156\n" +
        "BJNK is +240,-221 from QBCF\n" +
        "HHGCFD is at 19540,17768\n" +
        "TT is -14,-101 from HRKWF\n" +
        "MVQ is at 16232,19486\n" +
        "SDHS is +7,+65 from DJGH\n" +
        "HKCDCM is +225,-20 from FWT\n" +
        "BSB is -34,-370 from NKKWB\n" +
        "SF is at 15719,19677\n" +
        "RT is between PQRVN and FPSJQ\n" +
        "QBN is between NSTMP and HWSFQ\n" +
        "FTBM is at 20754,17503\n" +
        "PPGQDM is between TCPMQQ and HHSKH\n" +
        "RR is +144,+303 from VHDFCG\n" +
        "HWCFJ is between QH and HNMFK\n" +
        "JKSGK is +79,-179 from QVV\n" +
        "FPF is -80,+74 from WFWDWC\n" +
        "HBH is -19,-37 from SBKKJG\n" +
        "NHJ is at 16973,18756\n" +
        "TDNPWN is +65,-60 from HGK\n" +
        "SGPTSJ is +180,+239 from TJKBG\n" +
        "RW is -30,-214 from QJF\n" +
        "HCBVQ is +202,+50 from GNQFJG\n" +
        "HP is between NTDWSK and PFG\n" +
        "RR is between TDMVF and TMWC\n" +
        "WKR is +250,+40 from PDS\n" +
        "KWFCMB is between SKM and PVNSCK\n" +
        "CF is +101,+108 from QDKKFT\n" +
        "PCNJ is between JG and MGWTS\n" +
        "THF is between NPP and MBT\n" +
        "GTSFRR is between QH and HNMFK\n" +
        "JDN is +162,-213 from BMPSS\n" +
        "SQDRCN is at 16497,18839\n" +
        "DFNS is between QJF and DFRBM\n" +
        "WBWJ is -48,+108 from KGGQTP\n" +
        "FTK is at 17015,19085\n" +
        "WQHSH is +433,+126 from BRFSS\n" +
        "FFFMN is at 19721,17437\n" +
        "CTS is between SB and JJ\n" +
        "JWP is between GBPTPW and RDRNNQ\n" +
        "BRH is between BMKVNQ and FQV\n" +
        "BSB is -34,-370 from DS\n" +
        "PWPT is +222,+53 from SVCTK\n" +
        "FCFFQM is +208,+313 from GH\n" +
        "D is between TWKGN and TNB\n" +
        "DRF is between PTQKN and TQRRJ\n" +
        "FRT is +207,-147 from RBDT\n" +
        "NQT is between QFK and MWNWKC\n" +
        "MC is between WTSGC and FQ\n" +
        "HV is at 17166,18447\n" +
        "VNC is between NFHCDR and RMTQ\n" +
        "DWQP is at 19600,17388\n" +
        "VNC is between RMTQ and KCCN\n" +
        "PSKMFC is -319,+131 from DQKWFB\n" +
        "RRMFQ is between RRPV and BRSHKC\n" +
        "WFKQV is -15,+188 from PVH\n" +
        "RWGC is between FJV and FFFMN\n" +
        "KW is between PWPT and WVCGH\n" +
        "RT is between FPSJQ and MBFT\n" +
        "FVFGW is between NFBPCF and HVTPK\n" +
        "SJC is at 20022,18558\n" +
        "NNKWK is between VBMF and QGWVKD\n" +
        "PGSJWS is at 19253,18330\n" +
        "TNHCQ is between WHPQQ and MKSJ\n" +
        "DRPRGT is between DQVP and SBVGQH\n" +
        "SHB is -5,-270 from FKDN\n" +
        "Q is -1,-15 from CWD\n" +
        "RRT is between VMVRP and TDSHVM\n" +
        "VDFNNG is between N and GHVVRC\n" +
        "RJ is between BSG and DVQWW\n" +
        "DSMH is between PBGBQ and NB\n" +
        "JF is -140,-315 from WPTP\n" +
        "FMRS is +100,-29 from PMMC\n" +
        "QSNKJ is at 20646,17694\n" +
        "FNHKSK is -182,+102 from KH\n" +
        "SGPTV is +246,+41 from QPSNJ\n" +
        "HGHSW is between SR and WHWP\n" +
        "JPQFN is between TFNNP and WP\n" +
        "HHGCFD is -145,+111 from WBH\n" +
        "D is between THPPT and BGFG\n" +
        "VHFNM is -122,+281 from BVT\n" +
        "BSTRC is between WCJFFW and WNQP\n" +
        "HPC is +246,+167 from WQDVD\n" +
        "WBWJ is -258,+10 from TMVSC\n" +
        "WRSCQ is -174,-48 from PNQD\n" +
        "NWJVCQ is -195,-214 from TCPMQQ\n" +
        "CHTDF is at 19270,17381\n" +
        "NGBGFQ is at 15961,18832\n" +
        "HK is between FRSQH and SPQDF\n" +
        "TGJ is between NTNCQC and QTFSDF\n" +
        "RFM is between VFPPKF and CK\n" +
        "VKHRC is -165,+27 from NWPV\n" +
        "CTNSVD is +117,-255 from DHKBR\n" +
        "RNSBV is -375,+76 from PCJGNT\n" +
        "HVVFSH is -209,+240 from GMRRP\n" +
        "FPPWGP is between TBTQH and KR\n" +
        "TJBKVN is +3,-263 from HR\n" +
        "JHHHMJ is -288,+166 from MDQB\n" +
        "SDMVPS is +246,+41 from QPSNJ\n" +
        "SN is between KKDJM and Q\n" +
        "HSGPR is between SNTQ and HCBVQ\n" +
        "DDNB is between KFNMS and FSSDSH\n" +
        "VGP is +27,-148 from DQFQB\n" +
        "RKDV is between FGSPT and CT\n" +
        "GRD is -240,+221 from KMS\n" +
        "PBBK is -6,+68 from DT\n" +
        "FBVM is +87,-13 from RVNJ\n" +
        "MFPT is between RM and GN\n" +
        "QGD is +179,-110 from QSMD\n" +
        "QC is between FSS and RKDV\n" +
        "SRGQ is +190,+116 from KJMCF\n" +
        "TMGKGD is at 19786,17780\n" +
        "HVBT is at 15012,19990\n" +
        "NJKKSD is between NJT and NPMTT\n" +
        "PNQD is +186,+127 from MBWJKQ\n" +
        "VJNRH is +162,-213 from BMPSS\n" +
        "RM is +281,-155 from CDPF\n" +
        "JKGCS is between SJWBQF and DVPK\n" +
        "JBD is between VD and FSRWC\n" +
        "TWQCRG is between QPTFJV and QVFFN\n" +
        "PW is +387,+7 from PGSJWS\n" +
        "NJT is between GTDFN and WB\n" +
        "SBKKJG is +109,-33 from FPPWGP\n" +
        "CTTPH is at 15420,19325\n" +
        "TDCB is -172,+190 from HV\n" +
        "DJNTRT is -11,-115 from QJQSNC\n" +
        "PHWJ is between PRNCW and QJK\n" +
        "DJGH is -222,-53 from WVCGH\n" +
        "WVTBGM is between QWG and QNQCKD\n" +
        "DRVKCS is at 15914,19464\n" +
        "PC is +53,-109 from CWFMM\n" +
        "QJ is +51,+294 from JD\n" +
        "DV is at 15637,19191\n" +
        "MK is +331,+207 from BDHSRF\n" +
        "BGKR is +226,-17 from SBMM\n" +
        "HQTFNC is -207,+147 from CMSF\n" +
        "FTWFNC is at 19224,16411\n" +
        "RR is between VN and VPMTK\n" +
        "NNFNW is between RHWP and HGT\n" +
        "SWVC is between VFVBGK and CVDKBT\n" +
        "KDH is -314,+29 from CMDG\n" +
        "GDPVG is between VHGGV and GNPCWS\n" +
        "VVH is between JTDJMC and SBKKJG\n" +
        "KS is between NKRGP and SRMB\n" +
        "WWPC is +24,+228 from KFNMS\n" +
        "HFBQ is between WNV and JJVKS\n" +
        "PSKJB is -193,-175 from NTDWSK\n" +
        "TDSPJ is between TPW and QNQVR\n" +
        "DDNWMH is between BCJRVN and VJDTQ\n" +
        "WV is between THFCMT and PMMC\n" +
        "MGN is between VNCRJ and GQMSN\n" +
        "JK is between VKHRC and PQRVN\n" +
        "JV is between TQS and DWQP\n" +
        "KGQ is between TJBKVN and VQSWT\n" +
        "QNF is at 19280,17265\n" +
        "QKJR is -75,+22 from QNSRK\n" +
        "KD is between QFK and MWNWKC\n" +
        "TGS is between NMDPVJ and WSBD\n" +
        "WQH is between WMM and BTVCB\n" +
        "VHCTPJ is between QGN and RKD\n" +
        "KS is at 20179,17457\n" +
        "HCNMSW is at 19194,17666\n" +
        "FPHF is -3,+263 from VQSWT\n" +
        "SMR is -119,+59 from NWP\n" +
        "TPJWKG is -53,-68 from MGRMWC\n" +
        "QSPD is +116,-252 from NMQPD\n" +
        "TPJWKG is -53,-68 from RFD\n" +
        "HPG is between VCBTQ and MNSMBK\n" +
        "BSBT is between DJNTRT and KKBP\n" +
        "WHJH is -165,+75 from TRC\n" +
        "WQH is at 19828,17878\n" +
        "DMHDQ is between HPG and WPFQ\n" +
        "RFM is between VFPPKF and QPVMKN\n" +
        "JVRP is between KGCKFD and TTBVT\n" +
        "GBPTPW is -119,+341 from GJ\n" +
        "NHQKP is +16,-102 from WMM\n" +
        "RRT is between WSBD and NMDPVJ\n" +
        "NSDBWR is at 20724,17525\n" +
        "KWBKPV is -371,-237 from QKCRCJ\n" +
        "KDK is between BTG and SCSC\n" +
        "CW is -109,-214 from FTWFNC\n" +
        "DS is between DSF and DJJW\n" +
        "PVH is between GQMSN and VNCRJ\n" +
        "GTDFN is between VCQK and CCV\n" +
        "WFNQBH is between JRNQR and KFCFTR\n" +
        "FNGS is between BGFG and THPPT\n" +
        "SPWH is between TSMPVJ and HCGHPW\n" +
        "FGSTPQ is between SBM and NSDPT\n" +
        "QJNBTH is between KSRNF and K\n" +
        "QW is between WPNF and NFFSWQ\n" +
        "JV is +89,-160 from KFHSC\n" +
        "GFTJKB is between RWSPKR and THB\n" +
        "JTT is between GRD and SGPTV\n" +
        "HPC is between TQRRJ and PTQKN\n" +
        "MMNNCP is at 16854,19350\n" +
        "BNVT is between FMND and PSKJB\n" +
        "QSMD is at 16174,18916\n" +
        "KWFCMB is -77,+232 from WVSD\n" +
        "GFQ is at 15874,19496\n" +
        "GRGF is between KFCFTR and JRNQR\n" +
        "TGMMV is between NHQKP and DRWC\n" +
        "BHMWVB is -101,-44 from KNSJD\n" +
        "KHTCSB is +206,-130 from KQTB\n" +
        "HDDSNM is -39,+226 from CWJSRF\n" +
        "WBPGVW is between DNJ and FWW\n" +
        "PKR is -318,+3 from FRSQH\n" +
        "SC is between MQP and GVFD\n" +
        "DDNWMH is between HRCQKN and BCJRVN\n" +
        "RQBN is between MMWKBP and TMVSC\n" +
        "J is +308,-40 from VJM\n" +
        "TQKPVP is at 16071,19107\n" +
        "HRQFT is +232,-151 from NPK\n" +
        "VJT is -120,+96 from FBPPC\n" +
        "JHQVN is between NHW and HNNG\n" +
        "BS is -263,+252 from QPTFJV\n" +
        "PP is between SQDRCN and NQ\n" +
        "QFHF is between WDD and DMK\n" +
        "BHVD is -177,+242 from JP\n" +
        "S is between MQ and DN\n" +
        "BSTRC is between TBTQH and KR\n" +
        "MBT is -71,+80 from CFN\n" +
        "QV is between GHM and T\n" +
        "GG is between WBKPB and GVT\n" +
        "TD is +43,-210 from NTPHR\n" +
        "KTC is -173,+243 from GHTJ\n" +
        "SGR is between WTQP and FTBM\n" +
        "KJMCF is -219,+176 from TWQCRG\n" +
        "PCNJ is between JG and CCNG\n" +
        "FQV is +299,+232 from SB\n" +
        "FNRB is -209,-151 from KWHBV\n" +
        "CC is at 16147,19058\n" +
        "WJPG is between VKT and HPD\n" +
        "GPMPSV is between CVDKBT and VFVBGK\n" +
        "HHGK is -94,+351 from RRPV\n" +
        "C is between CTVNCC and RWSRPS\n" +
        "KGCKFD is between PKR and KH\n" +
        "PRHJ is between NQT and BT\n" +
        "BFJTGF is between WPBVT and TSW\n" +
        "JBD is +35,-316 from SWVC\n" +
        "BJV is -147,-10 from QTGC\n" +
        "QBFVJB is between SVCTK and DJGH\n" +
        "HMJWD is at 17317,19283\n" +
        "FR is -79,+179 from HSNJP\n" +
        "KFDG is at 18869,16772\n" +
        "QD is at 20410,17262\n" +
        "WPC is between MSTHWD and NJWMTN\n" +
        "VF is +150,-70 from QSTC\n" +
        "VGP is at 19601,17136\n" +
        "SKPSCW is between NQR and SRMB\n" +
        "DRGWV is +28,-140 from NGBGFQ\n" +
        "FK is between KTC and JB\n" +
        "JKH is between JWM and BBDRVK\n" +
        "KKCBRR is between FGGGWP and SWSW\n" +
        "NBHTBN is -100,+266 from BJ\n" +
        "CCV is -281,-263 from GFQ\n" +
        "FSSDSH is -24,-228 from TSCM\n" +
        "BWVQGQ is -44,-24 from QKR\n" +
        "BFJTGF is between WRC and PGTPHC\n" +
        "NQ is at 16615,18761\n" +
        "PJ is -119,+59 from NWP\n" +
        "TSQQ is +310,+84 from PRHJ\n" +
        "GCGJR is at 19268,18603\n" +
        "NPMTT is at 16270,19419\n" +
        "WD is at 20245,17294\n" +
        "NSTMP is +137,-12 from KRSHD\n" +
        "BJCNDH is between JWBGD and PBBK\n" +
        "SWGP is -124,-164 from VGWDR\n" +
        "QN is between VDFNNG and TKHKTW\n" +
        "GR is +100,-177 from DRBM\n" +
        "BSKKB is between PBDW and FND\n" +
        "JKK is between JHHHMJ and CBGC\n" +
        "WQQGWG is between DT and MBMR\n" +
        "KKDJM is between JWC and DDDN\n" +
        "JDJWP is between FTBM and FJVTKS\n" +
        "RRNG is at 15522,19862\n" +
        "VNPNG is at 19690,17743\n" +
        "CMDG is between NWJVCQ and TJGMH\n" +
        "PMDBM is -61,-251 from FBWB\n" +
        "PRHJ is between BT and RTSQTP\n" +
        "KJ is between B and FNRB\n" +
        "DDWP is between NWFSNP and TCFND\n" +
        "WGSQ is between DSMH and TVDG\n" +
        "FGGGWP is +271,+75 from NBDGS\n" +
        "SHOVEL is +220,+134 from JWP\n" +
        "SG is between DJJW and DSF\n" +
        "WVTBGM is at 19697,17521\n" +
        "PFJC is -417,-41 from QJFRR\n" +
        "K is at 16511,19560\n" +
        "WG is -199,+78 from HRQFT\n" +
        "JRW is between QJQSNC and TQVQ\n" +
        "RVRFV is -139,-360 from DQSD\n" +
        "NBF is between KTNKV and FBP\n" +
        "SR is +115,-119 from BFS\n" +
        "KQ is +47,-57 from QNQCKD\n" +
        "JSNNT is at 16722,18492\n" +
        "DFRBM is +30,+214 from KDBCT\n" +
        "FD is -135,-97 from VVHG\n" +
        "JJ is -299,-232 from BMKVNQ\n" +
        "RKC is at 20706,17911\n" +
        "TCJCNH is between MRFRDR and RHWP\n" +
        "DQVP is -346,+89 from CJCSNB\n" +
        "SDMVPS is between FVP and MGN\n" +
        "JTF is between RSGP and QRRHSH\n" +
        "GN is between DSGRB and VWNK\n" +
        "WTG is -133,+235 from VTQ\n" +
        "TDQFFS is between WTK and MG\n" +
        "GMRSQ is +89,+162 from TGSJ\n" +
        "WCJFFW is between BWDND and CFN\n" +
        "FVRHQS is +38,-432 from TNB\n" +
        "SPNG is between PPGQDM and JCNCQ\n" +
        "RVRFV is +6,+8 from BGKR\n" +
        "TWC is between MKSHFM and JRW\n" +
        "VCBTQ is -125,+114 from SCSC\n" +
        "WVSD is -70,+33 from RHQ\n" +
        "CCSN is +5,+270 from KKCBRR\n" +
        "SFKNF is +24,+87 from BVT\n" +
        "BQVQWT is between GNPCWS and VHGGV\n" +
        "FGSPT is -116,-31 from PJKWJ\n" +
        "HHSKH is +195,+214 from TJGMH\n" +
        "VJC is at 21794,17819\n" +
        "TNBP is +127,-101 from JPQFN\n" +
        "BQF is -95,-327 from WPC\n" +
        "MHQGW is +61,+251 from DQC\n" +
        "RRMFQ is between RKPMF and BRSHKC\n" +
        "FSQ is +192,-167 from DFBBQ\n" +
        "CHSFD is -234,-141 from WBPGVW\n" +
        "FQGFG is +56,-26 from VJKD\n" +
        "GNCD is between BHVD and TFCMDG\n" +
        "KDB is between FGNGCB and GGKJ\n" +
        "GHVVRC is +186,+173 from RN\n" +
        "FGSPT is -112,-100 from QJVDF\n" +
        "QF is between KG and RKC\n" +
        "TQRWH is at 19811,17106\n" +
        "HG is +111,+220 from BTNPKM\n" +
        "FVRHQS is between SPG and TPHW\n" +
        "VKT is +70,-35 from WMJQ\n" +
        "FTBNT is -35,-25 from HNNG\n" +
        "WQQGWG is between MBMR and KRSHD\n" +
        "DSBH is between GRD and QBCF\n" +
        "GFDQFT is -272,+73 from HKCDCM\n" +
        "ST is at 19714,18569\n" +
        "WNCK is between SPG and M\n" +
        "TKD is -122,+53 from DW\n" +
        "NKRGP is -167,+213 from CQC\n" +
        "BQVQWT is at 19315,16389\n" +
        "QDVHHT is +53,+7 from FFNW\n" +
        "TQS is -145,+111 from WBH\n" +
        "SHF is between QFHF and R\n" +
        "CW is -109,-214 from RWSRPS\n" +
        "G is between MB and GGNNQJ\n" +
        "GV is +161,-65 from QHFSMB\n" +
        "GRGF is between BGKBQV and BM\n" +
        "VCQK is at 15831,19205\n" +
        "TJPDKJ is -133,+235 from VTQ\n" +
        "SHF is between WWN and R\n" +
        "QVBTKT is between NB and PBGBQ\n" +
        "NQWGWH is -48,-170 from HMRPVF\n" +
        "DMHPQ is between GPMPSV and HJ\n" +
        "NQWGWH is at 19837,17110\n" +
        "SNMWDP is between GNPCWS and JBWR\n" +
        "BC is between GVFD and MQP\n" +
        "VJNRH is -128,-150 from WS\n" +
        "GNFDN is between TGJSV and NSV\n" +
        "HFBQ is between SJ and WNV\n" +
        "PFM is between KGPP and NS\n" +
        "PDN is at 19266,18072\n" +
        "HWCFJ is at 20007,17530\n" +
        "DSJJRC is -3,+62 from QKCRCJ\n" +
        "HMRPVF is -17,-278 from JNH\n" +
        "BKKBRS is -38,+84 from NMQGSF\n" +
        "TKD is -122,+53 from WFNQBH\n" +
        "HWBB is between VJC and VMFSTB\n" +
        "F is +229,+126 from NJKKSD\n" +
        "TQVQ is +11,+115 from KKBP\n" +
        "NSDPT is +18,-282 from QCF\n" +
        "HKHKTB is +2,+78 from RWN\n" +
        "KGQ is at 18568,16481\n" +
        "BSMDP is +34,+54 from NQWGWH\n" +
        "WJSDW is +298,+35 from WH\n" +
        "WW is at 18343,16973\n" +
        "TKJ is between BCSVVV and SV\n" +
        "VHCTPJ is between QGN and GJFS\n" +
        "TC is between QWG and QNQCKD\n" +
        "JWC is at 17518,19565\n" +
        "MR is between JKJ and CKS\n" +
        "PNQD is -139,-360 from DQSD\n" +
        "N is between GQ and PC\n" +
        "MB is -330,+154 from KFQSR\n" +
        "RTCT is between KPNT and QPS\n" +
        "BVT is +152,+262 from MKSHFM\n" +
        "PN is -319,+131 from DQKWFB\n" +
        "JKJ is +31,-376 from P\n" +
        "CHTDF is between HCNMSW and JTBTQ\n" +
        "HDRW is between CG and HG\n" +
        "VJKD is -33,-108 from HSGPR\n" +
        "FGSTPQ is between TWC and QBFVJB\n" +
        "JTF is between SNJNGN and SCJTR\n" +
        "CKS is between RRNG and HVBT\n" +
        "JWM is between QTKGF and CWJSRF\n" +
        "DSJJRC is -3,+62 from VMFSTB\n" +
        "RSHBG is at 16641,18632\n" +
        "HCGHPW is between NFBM and PCBGTG\n" +
        "CV is +246,+167 from WQDVD\n" +
        "KT is between THB and RWSPKR\n" +
        "KSRNF is at 16897,19028\n" +
        "CK is between VNPNG and TKRQG\n" +
        "GDJD is between QNQVR and TPW\n" +
        "PHQRGT is between PBK and WGCRM\n" +
        "WPFQ is -103,-20 from QSNKJ\n" +
        "JDJWP is between KPBR and WV\n" +
        "FHV is between VTQPD and BJV\n" +
        "NQT is +131,+72 from TW\n" +
        "PGTPHC is -147,+100 from FFKV\n" +
        "TKTKR is -288,+166 from MDQB\n" +
        "WFWDWC is +100,-177 from DRBM\n" +
        "GPFN is between SPG and X\n" +
        "JSQ is between BFS and GJJFF\n" +
        "CCNG is between PCBN and KDK\n" +
        "JP is at 17238,18510\n" +
        "NR is +236,-119 from WVWHDK\n" +
        "WKTCG is between HQTFNC and RBDT\n" +
        "JVRP is between KJS and GHTJ\n" +
        "THFCMT is -100,+29 from THVR\n" +
        "JF is -76,+175 from JTBTQ\n" +
        "NQR is at 20650,17192\n" +
        "TP is between PGTN and FKPF\n" +
        "TWKGN is -38,+432 from JJPSC\n" +
        "CTS is between MRFRDR and PBW\n" +
        "JVS is at 21554,17481\n" +
        "DJ is between GBP and BWCP\n" +
        "QVFFN is +263,-252 from FKFNG\n" +
        "SHK is -128,+217 from BBDRVK\n" +
        "RDRNNQ is between NBF and H\n" +
        "HRKWF is between NQJKHD and GKP\n" +
        "MK is -294,-72 from TGJ\n" +
        "FBP is -286,-114 from V\n" +
        "VRSB is at 20528,17880\n" +
        "GBK is between RMSWSD and DHTQKH\n" +
        "CWFMM is +276,+153 from SF\n" +
        "GTSRJ is between BJNK and KMS\n" +
        "WGVF is between TJQ and BQSFV\n" +
        "NP is -122,-13 from HQKSD\n" +
        "DHKBR is -100,+78 from WMQVC\n" +
        "QTGC is between WJPG and GDJK\n" +
        "BWDND is +71,-80 from NPP\n" +
        "HKKD is between GH and BRF\n" +
        "NSDVTW is between HGT and RHWP\n" +
        "CDPF is between PVKN and TB\n" +
        "JBWR is between SD and MJH\n" +
        "PDN is +331,+207 from BDHSRF\n" +
        "MMWKBP is between PBDW and FND\n" +
        "QSWWSS is +81,+27 from QJNBTH\n" +
        "FH is -97,-171 from FGGGWP\n" +
        "VD is -307,+308 from BGKBQV\n" +
        "DQNBNG is -61,+300 from VJC\n" +
        "TDNPWN is between BV and PDHGK\n" +
        "FKSJQ is between VFJ and GTSRJ\n" +
        "PVNSCK is between CNWV and PTR\n" +
        "NSV is at 19236,17118\n" +
        "NWFSNP is +17,+202 from PJ\n" +
        "JMDBSG is at 20126,17682\n" +
        "SC is between PBW and MRFRDR\n" +
        "HBH is -19,-37 from BPRB\n" +
        "PWHW is between NNKWK and HRFQMM\n" +
        "WSK is between BMQDB and WGTJMW\n" +
        "SRSHSD is -18,+282 from SBM\n" +
        "KJS is +173,-243 from JB\n" +
        "PFM is between DFBBQ and NS\n" +
        "NHC is between VCMSD and JVS\n" +
        "GFTJKB is between MMCP and TKTKR\n" +
        "JKH is at 18976,16550\n" +
        "HWTM is +212,+25 from DGFV\n" +
        "BM is +307,-308 from FSRWC\n" +
        "JHQVN is between NHW and CNDSB\n" +
        "PTR is -95,-171 from QNF\n" +
        "QJVDF is at 20246,17402\n" +
        "NBHTBN is +336,+108 from MGRMWC\n" +
        "QG is +65,-60 from HGK\n" +
        "TJKBG is between QTFSDF and NTNCQC\n" +
        "WW is +116,+6 from FSBHQ\n" +
        "QKBM is +417,+41 from PGMHT\n" +
        "VWNK is -78,+144 from RSHBG\n" +
        "RHHVW is between KDBCT and RW\n" +
        "GGKJ is +68,+43 from VN\n" +
        "BSBT is between HRFQMM and NNKWK\n" +
        "GJJFF is -115,+119 from WHWP\n" +
        "FB is -100,+78 from WMQVC\n" +
        "ND is between PGMHT and PFJC\n" +
        "V is between WN and FC\n" +
        "PHWJ is between PRNCW and TMWC\n" +
        "DDNB is at 19582,18250\n" +
        "HMHBGT is between JCNCQ and NCSPT\n" +
        "M is +224,-101 from RTCT\n" +
        "TGS is +58,+21 from THF\n" +
        "WVSV is between TGJ and DWQP\n" +
        "VBHSJD is between KKCBRR and SHB\n" +
        "SQNWBS is between BMQDB and WGTJMW\n" +
        "NNFNW is at 20280,17550\n" +
        "JJVKS is +116,+6 from FSBHQ\n" +
        "MQMNHD is -170,+49 from DDJJRR\n" +
        "GW is between JKSGK and HSNJP\n" +
        "RN is between CTTPH and NBKJDV\n" +
        "FSN is between ND and NB\n" +
        "KT is +79,-49 from TP\n" +
        "JGWDR is at 20256,17246\n" +
        "PVKN is at 15960,18979\n" +
        "MC is between HM and WSK\n" +
        "QJK is between QW and WHHFR\n" +
        "TVMRV is between FPHF and HR\n" +
        "CT is between VF and JM\n" +
        "SMR is at 19528,18107\n" +
        "DMHPQ is between NN and HJ\n" +
        "JDJWP is between KPBR and WGVF\n" +
        "RG is between KCCN and WRPT\n" +
        "DMHDQ is between FJBN and DNJ\n" +
        "QDVHHT is between VV and MQ\n" +
        "RQWRC is -48,+108 from KGGQTP\n" +
        "BJCNDH is +100,-115 from SBSKDK\n" +
        "JMFJ is between TKDCP and BMJ\n" +
        "NF is between TD and QV\n" +
        "SNTQ is at 15876,19900\n" +
        "TFCMDG is -92,-4 from NT\n" +
        "RDVSDH is +37,+292 from HKFTM\n" +
        "BSTRC is +14,+288 from BRH\n" +
        "HC is +21,+148 from W\n" +
        "WHHFR is between KJNFWC and GG\n" +
        "FRWKFM is between QF and RK\n" +
        "CHKHD is between FVMMF and KJNFWC\n" +
        "JNMDVQ is -108,+225 from TNHCQ\n" +
        "DQFQB is -232,+53 from PTC\n" +
        "WN is between KJ and CJ\n" +
        "WBBBK is between WKPS and QNSRK\n" +
        "HFTN is between HKHKTB and RDGFQT\n" +
        "KTNKV is between KSB and RCRFPT\n" +
        "RSFHWB is -70,+35 from HPD\n" +
        "TWQCRG is between KC and SS\n" +
        "DMK is between QG and QFPJWV\n" +
        "TFGS is at 16957,19291\n" +
        "QKJR is -75,+22 from BJ\n" +
        "FKPF is +63,+205 from JH\n" +
        "JMFJ is between TGMMV and BMJ\n" +
        "DDWP is between JWFP and TJM\n" +
        "PB is +248,+70 from FQGFG\n" +
        "JDN is at 19182,17867\n" +
        "KGQWD is +44,+24 from FS\n" +
        "FNGS is between FB and SWGP\n" +
        "WPBVT is between CJCSNB and KJFK\n" +
        "CMSQ is -281,-127 from BHMWVB\n" +
        "BQ is at 16718,19106\n" +
        "TDQFFS is between MHQGW and FBWB\n" +
        "BFTS is between TFGS and QSWWSS\n" +
        "JJGBP is between NFBPCF and HVTPK\n" +
        "PRGSKF is +112,+325 from CRB\n" +
        "VQF is between RGCF and GWMHFB\n" +
        "GHM is at 17246,19179\n" +
        "GCGJR is between DVQWW and BSG\n" +
        "HWBB is at 21884,17715\n" +
        "PQ is between TTC and BQF\n" +
        "CHKHD is between WWPC and TSCM\n" +
        "B is -214,+146 from GWBBJC\n" +
        "VVHG is between DFNS and KF\n" +
        "CWD is +3,-256 from HFKV\n" +
        "FPB is between KPNT and QPS\n" +
        "MPRV is between TDQFFS and DGFV\n" +
        "WNCK is between FVP and BPRB\n" +
        "HFKV is at 16918,19760\n" +
        "NKSC is between JT and RVNJ\n" +
        "HGHSW is between NN and NBDGS\n" +
        "FPF is -80,+74 from WHJH\n" +
        "PGSJWS is -104,+361 from VCR\n" +
        "TVMRV is +374,+53 from PDRSQH\n" +
        "WRSCQ is -174,-48 from KDB\n" +
        "WQHSH is +433,+126 from KPWDS\n" +
        "KNSJD is at 19754,16758\n" +
        "CG is at 19301,16024\n" +
        "SPQDF is +318,-3 from KH\n" +
        "NSV is +43,+6 from BGVBNV\n" +
        "NFHCDR is +44,+60 from KGTFG\n" +
        "TTBVT is at 18960,17050\n" +
        "KG is at 20548,17917\n" +
        "WGSQ is between WCJFFW and TVDG\n" +
        "TMGKGD is between QCF and SRSHSD\n" +
        "JKK is between DQC and PMDBM\n" +
        "HRCQKN is -1,+124 from WGVF\n" +
        "FSP is at 19921,17551";
  }
}
