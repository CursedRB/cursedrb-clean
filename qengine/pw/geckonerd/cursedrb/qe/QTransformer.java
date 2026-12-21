package pw.geckonerd.cursedrb.qe;

import javassist.ClassPool;
import javassist.CtClass;
import javassist.CtMethod;

public interface QTransformer {
    public void instrument(CtClass clazz, ClassPool pool, CtMethod method) throws Exception;
}
