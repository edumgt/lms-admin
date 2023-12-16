package main.java.app.hgm.bbs;

import java.util.List;
import org.apache.ibatis.annotations.Param;

public abstract interface bbsMapper
{
  public abstract int countByExample(bbsExample parambbsExample);

  public abstract int deleteByExample(bbsExample parambbsExample);

  public abstract int deleteByPrimaryKey(Integer paramInteger);

  public abstract int insert(bbs parambbs);

  public abstract int insertSelective(bbs parambbs);

  public abstract List<bbs> selectByExample(bbsExample parambbsExample);

  public abstract bbs selectByPrimaryKey(Integer paramInteger);

  public abstract int updateByExampleSelective(@Param("record") bbs parambbs, @Param("example") bbsExample parambbsExample);

  public abstract int updateByExample(@Param("record") bbs parambbs, @Param("example") bbsExample parambbsExample);

  public abstract int updateByPrimaryKeySelective(bbs parambbs);

  public abstract int updateByPrimaryKey(bbs parambbs);
}
