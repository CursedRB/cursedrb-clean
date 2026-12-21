package pw.geckonerd.cursedrb.qe;

import javassist.ClassPool;
import javassist.CtClass;
import javassist.CtConstructor;

public interface QCtorTransformer {
    public void instrument(CtClass clazz, ClassPool pool, CtConstructor ctor) throws Exception;   
}