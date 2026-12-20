//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.screen;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.time.Instant;

public final class DisclaimerAcceptance {
  private static Path path;
  private static final String ACCEPTANCE_FILE_NAME = "disclaimer-accepted.txt";
  public static final String[] DISCLAIMER_PARAGRAPHS;
  public static boolean accepted;
  public static final String DISCLAIMER_TITLE = "Block Delta 免责声明与使用条款";

  public static void accept() {
    DisclaimerAcceptance.accepted = true;
    if (DisclaimerAcceptance.path == null) {
      return;
    }
    try {
      Files.createDirectories(DisclaimerAcceptance.path, (FileAttribute<?>[]) new FileAttribute[0]);
      Files.writeString(
          (DisclaimerAcceptance.path).resolve("disclaimer-accepted.txt"),
          (CharSequence) ("accepted=true\naccepted_at=" + Instant.now() + "\n"),
          StandardCharsets.UTF_8,
          new OpenOption[0]);
    } catch (final IOException ex) {
    }
  }

  public static boolean isAccepted() {
    return DisclaimerAcceptance.accepted;
  }

  public static void initialize(final Path path) {
    DisclaimerAcceptance.path = path;
    DisclaimerAcceptance.accepted =
        Files.isRegularFile((path).resolve("disclaimer-accepted.txt"), new LinkOption[0]);
  }

  static {
    DISCLAIMER_PARAGRAPHS =
        new String[] {
          "一、总则与接受",
          "本模组《Block Delta》（以下简称“本模组”）由个人开发者以非官方、非商业的方式制作，免费提供给 Minecraft"
              + " 玩家使用。在启动游戏并进入主界面之前，您必须完整阅读本免责声明与使用条款。点击“同意”表示您已逐条阅读、理解并自愿接受本声明的全部内容；点击“拒绝”将立即关闭游戏，本模组不会被加载或使用。若您不同意本声明的任何部分，请不要安装或使用本模组。",
          "",
          "二、非官方同人性质",
          "本模组属于非官方同人作品，不是 Mojang Studios、Microsoft、Mojang AB"
              + " 或其关联公司的官方产品，也未获得上述任何主体的授权、认可或背书。本模组与任何游戏发行商、平台运营方、服务器运营方均不存在隶属、合作、代理或其他关联关系；与相关游戏及其权利方同样不存在隶属、授权或合作关系。本模组中出现的第三方名称、商标、标识、角色、造型、图像、音频及其他素材，其权利均归各自权利人所有，仅用于同人创作、说明、评论与兼容目的。",
          "",
          "三、素材权利归属与不主张权利",
          "本模组中的刀具造型、模型网格、基础色／法线／金属度粗糙度／遮罩等贴图、着色器代码、动画数据与音效，其原始著作权与商标权归各自权利方所有。本模组仅以同人创作与技术研究为目的进行呈现，不对上述素材主张任何所有权或其他权利。若任何权利方认为本模组侵犯其权益，可通过本模组的发布页面联系作者，作者将在收到通知后立即停止分发并移除相关内容，无需其他条件。",
          "",
          "四、允许的使用方式",
          "在遵守本声明以及 Minecraft"
              + " 最终用户许可协议（EULA）的前提下，您可以：一、在个人设备上免费安装并运行本模组；二、在私人服务器或与朋友联机时使用；三、在整合包中收录本模组，前提是保留本声明的完整内容、保留作者署名与下载来源，且不向使用者收取任何额外费用，也不将本模组作为付费商品的主体卖点。",
          "",
          "五、禁止的行为",
          "未经作者事先书面许可，您不得：一、将本模组或其任何部分用于商业用途，包括付费服务器、付费整合包、付费下载、付费墙、会员专享、众筹或订阅解锁、广告分成，以及将本模组上传至任何付费下载站；二、对发布包进行反编译、反混淆、破解或去除保护措施；三、单独提取本模组中的模型、贴图、材质、着色器、动画或音效文件用于其他作品；四、转售、再分发或公开传播修改后的版本；五、移除、隐藏或篡改版权声明、作者署名、版本信息与本免责声明。",
          "",
          "六、修改与学习用途",
          "您可以出于个人学习目的在本地修改本模组文件，但不得将修改后的版本以原作者名义发布或分发，也不得删除、隐藏或篡改版权声明与本声明。作者不对任何第三方修改版本的安全性、稳定性、合法性或兼容性负责，由此产生的一切后果由修改者与使用者自行承担。",
          "",
          "七、无任何明示或默示担保",
          "本模组按“现状”和“可用”状态提供，不附带任何形式的明示或默示担保，包括但不限于适销性、特定用途适用性、不侵权、无病毒、无缺陷、持续可用，以及与其他模组、光影、资源包、服务器插件或特定游戏版本兼容的担保。作者不承诺修复任何缺陷，也不承诺提供技术支持、更新、维护或长期可用性。",
          "",
          "八、使用风险与责任限制",
          "安装、运行、更新或卸载本模组，可能因游戏版本不匹配、模组冲突、硬件性能不足、显卡驱动异常、系统环境差异或误操作等原因，导致游戏崩溃、画面异常、存档损坏、数据丢失、设备过热或其他直接或间接损失。您应自行备份存档并承担全部使用风险。在适用法律允许的最大范围内，作者及其贡献者不对因使用或无法使用本模组而产生的任何直接、间接、偶然、特殊、惩罚性或后果性损失承担责任，包括但不限于数据丢失、设备损坏、利润损失、账号封禁、服务器处罚以及第三方索赔。",
          "",
          "九、第三方组件与依赖",
          "本模组依赖并可能包含第三方开源组件，例如 Minecraft、Fabric Loader、Fabric API、Forge、JOML、Gson"
              + " 等，这些组件分别适用其自身的许可协议。本声明不改变、不替代上述任何许可条款；如本声明与第三方许可存在冲突，以第三方许可为准。您应自行遵守所使用平台、服务器及组件的最新条款与规定。",
          "",
          "十、隐私与网络行为",
          "本模组不收集、不上传、不出售您的个人信息，不包含遥测、广告、远程控制或后台下载功能。除您主动加入的多人游戏所需的正常网络通信外，本模组不会建立额外连接。",
          "",
          "十一、内容与合规",
          "本模组仅提供客户端视觉与交互内容，不包含赌博、色情、暴力引导、政治宣传或其他违反所在地法律法规的内容。您应确保在您所在国家或地区安装和使用本模组不违反当地法律、平台规则及服务器规定。未成年人应在监护人知情并同意的前提下使用本模组；因您违反上述规定而产生的任何后果，由您自行承担。",
          "",
          "十二、声明变更与终止",
          "作者有权随时修改、暂停或终止本模组的分发，并可更新本声明内容。更新后的声明会随新版本一同发布，继续使用即视为接受更新后的全部条款。若您不同意本声明的任何内容，请立即停止使用、关闭游戏并删除本模组的全部文件。",
          "",
          "十三、其他",
          "本声明未尽事宜，适用 Minecraft EULA"
              + " 及相关开源许可。若本声明的任何条款被认定为无效或不可执行，其余条款仍应保持完整效力。本声明以中文为准，任何翻译版本仅供参考。点击“同意”表示您已阅读、理解并自愿承担使用本模组的全部风险。"
        };
  }

  private DisclaimerAcceptance() {}
}
