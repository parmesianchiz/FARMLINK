import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import javax.swing.*;

/** One stop of the guided tutorial: which button(s) to highlight and what to say, in English and Tagalog. */
class TourStep {
    final Runnable before;
    final String titleEn, textEn, titleTl, textTl;
    final Component[] targets;

    TourStep(Runnable before, String titleEn, String textEn, String titleTl, String textTl,
             Component... targets) {
        this.before = before;
        this.titleEn = titleEn;
        this.textEn = textEn;
        this.titleTl = titleTl;
        this.textTl = textTl;
        this.targets = targets;
    }
}
