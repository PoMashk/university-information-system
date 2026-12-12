import com.vp.plugin.*;
import com.vp.plugin.model.*;
import com.vp.plugin.model.factory.IModelElementFactory;
import com.vp.plugin.diagram.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.awt.Point;

public class ModelBuilder implements VPPlugin, VPPluginCommandLineSupport {
    private final IModelElementFactory f = IModelElementFactory.instance();
    private final ApplicationManager app = ApplicationManager.instance();
    private final DiagramManager dm = app.getDiagramManager();
    private final Map<String,IClass> classes = new LinkedHashMap<>();
    private Path root;
    private Path output;
    private IUseCase projectAssignment;
    private final Map<String,IShapeUIModel> lifeShapes=new HashMap<>();
    private final Map<String,IActivation> activations=new HashMap<>();
    public void loaded(VPPluginInfo info) {}
    public void unloaded() {}
    public void invoke(String[] args) {
        try {
            root = Paths.get(args[0]);
            output = args.length > 2 ? Paths.get(args[2]) : root;
            // Command line loads the empty seed project before invoking this plug-in.
            if (args.length > 1 && args[1].equals("initial")) initial();
            else if (args.length > 1 && args[1].equals("portable")) savePortableProject();
            else complete();
        } catch (Throwable e) {
            e.printStackTrace();
            try { Files.writeString(root.resolve("build/model-error.txt"), e.toString()); } catch(Exception ignored) {}
            throw new RuntimeException(e);
        }
    }
    private IClass cls(String name) {
        IClass c=f.createClass(); c.setName(name); c.setVisibility(IClass.VISIBILITY_PUBLIC); classes.put(name,c); return c;
    }
    private void attr(IClass c,String name,String type) { IAttribute a=c.createAttribute(); a.setName(name); a.setType(type); a.setVisibility(IAttribute.VISIBILITY_PRIVATE); }
    private void op(IClass c,String name,String type,String...params) {
        IOperation o=c.createOperation(); o.setName(name); o.setReturnType(type); o.setVisibility(IOperation.VISIBILITY_PUBLIC);
        for(int i=0;i<params.length;i+=2) { IParameter p=o.createParameter(); p.setName(params[i]); p.setType(params[i+1]); }
    }
    private void initial() throws Exception {
        // Initial design: domain classes, attributes and operations, before generation.
        IClass u=cls("University"); attr(u,"name","String"); op(u,"getNumberOfEmployees","int"); op(u,"buildSummary","String");
        IClass faculty=cls("Faculty"); attr(faculty,"name","String"); op(faculty,"appointDean","void","dean","Employee");
        IClass institute=cls("Institute"); attr(institute,"name","String"); attr(institute,"address","String");
        IClass employee=cls("Employee"); employee.setAbstract(true); attr(employee,"socialSecurityNumber","String"); attr(employee,"name","String"); attr(employee,"email","String");
        IClass research=cls("ResearchEmployee"); attr(research,"researchArea","String"); op(research,"attachToInstitute","void","institute","Institute");
        IClass admin=cls("AdministrativeEmployee"); IClass lecturer=cls("Lecturer"); op(lecturer,"assignCourse","void","course","Course");
        IClass project=cls("Project"); attr(project,"name","String"); attr(project,"startingDate","java.time.LocalDate"); attr(project,"endDate","java.time.LocalDate"); op(project,"addParticipant","ProjectParticipation","employee","ResearchEmployee","hours","int");
        IClass participation=cls("ProjectParticipation"); attr(participation,"hours","int");
        IClass course=cls("Course"); attr(course,"id","String"); attr(course,"name","String"); attr(course,"weeklyDuration","int");
        com.vp.plugin.model.IPackage pkg=f.createPackage(); pkg.setName("university"); for(IClass c:classes.values()) pkg.addChild(c);
        general(employee,research); general(employee,admin); general(research,lecturer);
        app.getProjectManager().getProject().setName("UniversityInformationSystem - initial design");
        classDiagram("01 Initial domain design",false);
        app.getProjectManager().saveProjectAs(root.resolve("model/InitialDesign.vpp").toFile());
        System.out.println("INITIAL_MODEL_SAVED");
    }
    private void general(IClass parent,IClass child) { IGeneralization g=f.createGeneralization(); g.setFrom(parent);g.setTo(child); }
    private IShapeUIModel shape(IDiagramUIModel d,IModelElement m,int x,int y,int w,int h) { IShapeUIModel s=(IShapeUIModel)dm.createDiagramElement(d,m);s.setBounds(x,y,w,h);s.setBackground(java.awt.Color.WHITE);s.resetCaption(); return s; }
    private IDiagramUIModel diagram(String type,String name) { IDiagramUIModel d=dm.createDiagram(type);d.setName(name);d.setGridVisible(false);return d; }
    private void export(IDiagramUIModel d,String name) throws Exception {
        ExportDiagramAsImageOption option=new ExportDiagramAsImageOption(ExportDiagramAsImageOption.IMAGE_TYPE_PNG);
        option.setTextAntiAliasing(true); option.setGraphicAntiAliasing(true);
        app.getModelConvertionManager().exportDiagramAsImage(d,output.resolve("docs/diagrams/"+name+".png").toFile(),option);
    }
    private void classDiagram(String name,boolean reverse) throws Exception {
        IDiagramUIModel d=diagram(DiagramManager.DIAGRAM_TYPE_CLASS_DIAGRAM,name);
        Map<IModelElement,IShapeUIModel> shapes=new HashMap<>();
        int index=0;
        for(IClass c:classes.values()) { int col=index%3,row=index/3; IShapeUIModel s=shape(d,c,40+col*550,40+row*650,500,600); s.setRequestFitSize(true); shapes.put(c,s); index++; }
        for(IModelElement model:app.getProjectManager().getProject().toAllLevelModelElementArray()) {
            if(model instanceof IRelationship) {
                IRelationship rel=(IRelationship)model;
                if(shapes.containsKey(rel.getFrom())&&shapes.containsKey(rel.getTo())) dm.createConnector(d,rel,shapes.get(rel.getFrom()),shapes.get(rel.getTo()),null);
            }
        }
        dm.layout(d,DiagramManager.LAYOUT_HIERARCHIC);
        export(d,reverse?"classes":"initial-classes");
    }
    private void complete() throws Exception {
        InstantReverseOption option=new InstantReverseOption(); option.setLanguage(InstantReverseOption.LANGUAGE_JAVA);
        option.setJavaPathType(InstantReverseOption.JAVA_PATH_TYPE_FOLDER); option.setJavaSourceType(InstantReverseOption.JAVA_SOURCE_TYPE_SOURCE);
        option.setReversePath(root.resolve("src/main/java").toFile()); option.setOverwrite(true);
        app.getModelConvertionManager().instantReverse(option);
        for(IModelElement m:app.getProjectManager().getProject().toAllLevelModelElementArray())
            if(m instanceof IClass && m.getName()!=null && !m.getName().isEmpty()) classes.put(m.getName(),(IClass)m);
        if(!classes.containsKey("University")||!classes.containsKey("ConsoleApp")) throw new IllegalStateException("Reverse did not find application classes: "+classes.keySet());
        app.getProjectManager().getProject().setName("UniversityInformationSystem");
        classDiagram("01 Classes - reverse engineered Java",true);
        domainDiagram();
        useCases(); sequence(); activity();
        savePortableProject();
        StringBuilder manifest=new StringBuilder();
        for(IClass c:classes.values()) {
            manifest.append(c.getName()).append('\n');
            for(IOperation o:c.toOperationArray()) manifest.append("  ").append(o.getName()).append(" : ").append(o.getReturnTypeAsString()).append('\n');
        }
        Files.writeString(output.resolve("evidence/reverse-model.txt"),manifest.toString());
        System.out.println("FINAL_MODEL_SAVED: "+classes.size()+" classes");
    }
    private void savePortableProject() throws IOException {
        int updated = 0;
        String sourceDirectory = "/src/main/java/university/";
        for (IModelElement model : app.getProjectManager().getProject().toAllLevelModelElementArray()) {
            if (!(model instanceof IClass)) continue;
            for (IReference reference : ((IClass) model).toReferenceArray()) {
                if (!"source".equals(reference.getName())) continue;
                String url = reference.getUrl();
                if (url == null) continue;
                String path = url.replace('\\', '/');
                int source = path.lastIndexOf(sourceDirectory);
                if (source < 0 || !path.matches("^[A-Za-z]:/.*\\.java$")) continue;
                reference.setType(IReference.TYPE_URL);
                reference.setUrl("https://github.com/PoMashk/university-information-system/blob/main" + path.substring(source));
                updated++;
            }
        }
        if (!app.getProjectManager().saveProjectAs(output.resolve("model/UniversityModel.vpp").toFile()))
            throw new IOException("Unable to save Visual Paradigm project");
        app.getModelConvertionManager().exportXML(output.resolve("model/UniversityInformationSystem.xml").toFile());
        System.out.println("PORTABLE_SOURCE_REFERENCES: " + updated);
    }
    private void association(IDiagramUIModel d,Map<String,IShapeUIModel> shapes,String from,String to,String role,String a,String b,boolean composition) {
        IAssociation rel=f.createAssociation();rel.setFrom(classes.get(from));rel.setTo(classes.get(to));
        IAssociationEnd left=(IAssociationEnd)rel.getFromEnd(),right=(IAssociationEnd)rel.getToEnd();
        left.setMultiplicity(a);right.setMultiplicity(b);right.setName(role);
        if(composition) left.setAggregationKind(IAssociationEnd.AGGREGATION_KIND_COMPOSITED);
        dm.createConnector(d,rel,shapes.get(from),shapes.get(to),null);
    }
    private void domainDiagram() throws Exception {
        IDiagramUIModel d=diagram(DiagramManager.DIAGRAM_TYPE_CLASS_DIAGRAM,"02 Domain relationships and multiplicities");
        Map<String,IShapeUIModel> shapes=new HashMap<>(); String[] names={"University","Faculty","Institute","Employee","ResearchEmployee","Lecturer","AdministrativeEmployee","Project","ProjectParticipation","Course"};
        for(int i=0;i<names.length;i++) { IShapeUIModel s=shape(d,classes.get(names[i]),40+(i%3)*400,40+(i/3)*350,350,300);((com.vp.plugin.diagram.shape.IClassUIModel)s).setShowOperationType(com.vp.plugin.diagram.shape.IClassUIModel.OP_SHOW_TYPE_NONE);s.setRequestFitSize(true);shapes.put(names[i],s); }
        association(d,shapes,"University","Faculty","faculties","1","0..*",true);
        association(d,shapes,"Faculty","Institute","institutes","1","0..*",true);
        association(d,shapes,"University","Employee","employees","1","0..*",false);
        association(d,shapes,"University","Project","projects","1","0..*",false);
        association(d,shapes,"University","Course","courses","1","0..*",false);
        association(d,shapes,"Faculty","Employee","dean","0..*","1",false);
        association(d,shapes,"ResearchEmployee","Institute","institutes","0..*","1..*",false);
        association(d,shapes,"Project","ProjectParticipation","participations","1","0..*",true);
        association(d,shapes,"ProjectParticipation","ResearchEmployee","employee","0..*","1",false);
        association(d,shapes,"Lecturer","Course","courses","0..*","0..*",false);
        for(IModelElement m:app.getProjectManager().getProject().toAllLevelModelElementArray()) if(m instanceof IGeneralization) {
            IGeneralization g=(IGeneralization)m;
            if(g.getFrom()!=null&&g.getTo()!=null&&shapes.containsKey(g.getFrom().getName())&&shapes.containsKey(g.getTo().getName())) dm.createConnector(d,g,shapes.get(g.getFrom().getName()),shapes.get(g.getTo().getName()),null);
        }
        dm.layout(d,DiagramManager.LAYOUT_HIERARCHIC);export(d,"domain");
    }
    private void useCases() throws Exception {
        IDiagramUIModel d=diagram(DiagramManager.DIAGRAM_TYPE_USE_CASE_DIAGRAM,"03 Use cases - University information system");
        ISystem system=f.createSystem();system.setName("Университетская информационная система");
        IShapeUIModel boundary=shape(d,system,300,30,700,1450);
        IActor actor=f.createActor();actor.setName("Оператор университета");IShapeUIModel actorShape=shape(d,actor,30,700,190,120);
        String[] cases={"UC01 Зарегистрировать сотрудника","UC02 Создать факультет","UC03 Создать кафедру","UC04 Назначить декана","UC05 Прикрепить сотрудника к кафедре","UC06 Создать научный проект","UC07 Назначить сотрудника в проект","UC08 Создать учебный курс","UC09 Назначить курс преподавателю","UC10 Просмотреть сведения университета","UC11 Загрузить демонстрационные данные"};
        for(int i=0;i<cases.length;i++) {
            IUseCase uc=f.createUseCase();uc.setName(cases[i]);system.addChild(uc);
            if (i == 6) projectAssignment = uc;
            IShapeUIModel s=shape(d,uc,440,110+i*120,500,80);boundary.addChild(s);
            IAssociation rel=f.createAssociation();rel.setFrom(actor);rel.setTo(uc);dm.createConnector(d,rel,actorShape,s,null);
        }
        export(d,"use-cases");
    }
    private IInteractionLifeLine lifeline(IDiagramUIModel d,String name,String type,int x,int top,int width,int start,int finish) {
        IInteractionLifeLine l=f.createInteractionLifeLine();l.setName(name);l.setBaseClassifier(classes.get(type));
        ((IInteractionDiagramUIModel)d).getRootFrame(true).addChild(l);
        lifeShapes.put(l.getId(),shape(d,l,x,top,width,520-top));
        IActivation activation=f.createActivation();l.addActivation(activation);
        shape(d,activation,x+width/2-4,start,12,finish-start);
        activations.put(l.getId(),activation);
        return l;
    }
    private void message(IDiagramUIModel d,IInteractionLifeLine from,IInteractionLifeLine to,String name,String owner,String operation,int y,int x1,int x2) {
        boolean creation = owner.equals(operation);
        IMessage m=f.createMessage();m.setName(name);m.setFrom(from);m.setTo(to);
        m.setType(creation ? IMessage.TYPE_CREATE_MESSAGE : IMessage.TYPE_MESSAGE);
        if (!creation) m.setName("");
        IOperation target = Objects.requireNonNull(classes.get(owner).getOperationByName(operation), operation);
        if (creation) {
            IActionTypeCreate action=f.createActionTypeCreate();
            action.setTarget(target.getName());
            m.setActionType(action);
        } else {
            IActionTypeCall action=f.createActionTypeCall();
            action.setOperation(target);
            m.setActionType(action);
        }
        m.setFromActivation(activations.get(from.getId()));m.setToActivation(activations.get(to.getId()));
        ((IInteractionDiagramUIModel)d).getRootFrame(true).addChild(m);
        IShapeUIModel s1=lifeShapes.get(from.getId()),s2=lifeShapes.get(to.getId());
        com.vp.plugin.diagram.connector.IMessageUIModel connector=(com.vp.plugin.diagram.connector.IMessageUIModel)dm.createConnector(d,m,s1,s2,new Point[]{new Point(x1,y),new Point(x2,y)});
        connector.setShowMessageOperationSignature(com.vp.plugin.diagram.connector.IMessageUIModel.SHOW_MSG_OPERATION_SIGNATURE_SHOW);
        connector.setShowParameterNamesInMessageOperationSignature(com.vp.plugin.diagram.connector.IMessageUIModel.SHOW_PARAM_NAMES_IN_MESSAGE_OPERATION_SIGNATURE_SHOW);
        connector.setShowArgumentsInMessageOperationSignature(com.vp.plugin.diagram.connector.IMessageUIModel.SHOW_ARGS_IN_MESSAGE_OPERATION_SIGNATURE_HIDE);
        connector.setShowParameterTypesInMessageOperationSignature(com.vp.plugin.diagram.connector.IMessageUIModel.SHOW_PARAM_TYPES_IN_MESSAGE_OPERATION_SIGNATURE_HIDE);
        connector.setShowReturnTypeInMessageOperationSignature(com.vp.plugin.diagram.connector.IMessageUIModel.SHOW_RETURN_TYPE_IN_MESSAGE_OPERATION_SIGNATURE_HIDE);
        connector.setShowMessageName(creation ? com.vp.plugin.diagram.connector.IMessageUIModel.SHOW_MESSAGE_NAME_YES : com.vp.plugin.diagram.connector.IMessageUIModel.SHOW_MESSAGE_NAME_NO);
        connector.resetCaption();
    }
    private void sequence() throws Exception {
        IDiagramUIModel d=diagram(DiagramManager.DIAGRAM_TYPE_INTERACTION_DIAGRAM,"04 UC07 Assign researcher to project - success");
        projectAssignment.addSubDiagram(d);
        IInteractionLifeLine console=lifeline(d,"console","ConsoleApp",30,50,180,100,465);
        IInteractionLifeLine university=lifeline(d,"university","University",390,50,180,150,445);
        IInteractionLifeLine project=lifeline(d,"project","Project",750,50,180,230,425);
        IInteractionLifeLine participation=lifeline(d,"participation","ProjectParticipation",1100,315,230,350,380);
        message(d,console,university,"assignToProject(employee, project, hours)","University","assignToProject",150,120,480);
        message(d,university,project,"addParticipant(employee, hours)","Project","addParticipant",230,480,840);
        message(d,project,participation,"ProjectParticipation(employee, this, hours)","ProjectParticipation","ProjectParticipation",330,840,1100);
        INOTE note=f.createNOTE();note.setDocumentation("UC07: оператор выбрал зарегистрированного научного сотрудника, проект и положительные часы.\nProject создаёт ProjectParticipation и возвращает его.\nПри повторном назначении или hours <= 0 операция отклоняется без изменения списка.");shape(d,note,30,710,950,110);
        export(d,"sequence-uc07");
    }
    private void activity() throws Exception {
        IDiagramUIModel d=diagram(DiagramManager.DIAGRAM_TYPE_ACTIVITY_DIAGRAM,"05 UC07 Assign researcher to project - validation");
        projectAssignment.addSubDiagram(d);
        IInitialNode start=f.createInitialNode(); IShapeUIModel a=shape(d,start,420,30,30,30);
        IActivityAction select=f.createActivityAction();select.setName("Оператор выбирает сотрудника, проект и вводит часы");IShapeUIModel b=shape(d,select,230,110,410,70);
        IDecisionNode valid=f.createDecisionNode();valid.setName("Данные корректны?");IShapeUIModel c=shape(d,valid,405,240,60,60);
        IActivityAction save=f.createActivityAction();save.setName("Создать ProjectParticipation и добавить в проект");IShapeUIModel e=shape(d,save,80,400,330,70);
        IActivityAction error=f.createActivityAction();error.setName("Показать ошибку; данные не изменять");IShapeUIModel g=shape(d,error,530,400,330,70);
        IActivityFinalNode end=f.createActivityFinalNode();IShapeUIModel h=shape(d,end,420,600,30,30);
        flow(d,start,select,a,b,"");flow(d,select,valid,b,c,"");
        flow(d,valid,save,c,e,"да");
        flow(d,valid,error,c,g,"нет");flow(d,save,end,e,h,"");flow(d,error,end,g,h,"");
        export(d,"activity-uc07");
    }
    private void flow(IDiagramUIModel d,IModelElement from,IModelElement to,IShapeUIModel a,IShapeUIModel b,String guard) { IControlFlow r=f.createControlFlow();r.setFrom(from);r.setTo(to);r.setGuard(guard);dm.createConnector(d,r,a,b,null).resetCaption(); }
}
